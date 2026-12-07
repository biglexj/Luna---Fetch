#!/usr/bin/env bun
import { publishRelease } from "../../Scripts/releases/aurora-publisher.ts";
import { createHash } from "node:crypto";
import { existsSync, readdirSync, readFileSync, statSync, writeFileSync } from "node:fs";
import { resolve, join } from "node:path";

const root = resolve(import.meta.dir, "..");

function readJson(path: string): any {
    return JSON.parse(readFileSync(path, "utf-8"));
}

function sha256(filePath: string): string {
    const buffer = readFileSync(filePath);
    return createHash("sha256").update(buffer).digest("hex");
}

function runCmdSync(cmd: string[], cwd = root): { stdout: string; stderr: string; code: number } {
    const res = Bun.spawnSync(cmd, { cwd, stdout: "pipe", stderr: "pipe" });
    return {
        stdout: res.stdout.toString().trim(),
        stderr: res.stderr.toString().trim(),
        code: res.exitCode ?? 0,
    };
}

function readGradleVersion(): { versionName: string; versionCode: number } {
    const props = readFileSync(join(root, "gradle.properties"), "utf-8");
    const nameMatch = props.match(/^lunafetch\.versionName=(\d+\.\d+\.\d+)\r?$/m);
    const codeMatch = props.match(/^lunafetch\.versionCode=(\d+)\r?$/m);
    return {
        versionName: nameMatch ? nameMatch[1] : readJson(join(root, "package.json")).version,
        versionCode: codeMatch ? parseInt(codeMatch[1], 10) : 26,
    };
}

function getVersionCode(): number {
    return readGradleVersion().versionCode;
}

function parseSemver(v: string): [number, number, number] | null {
    const match = v.trim().match(/^(\d+)\.(\d+)\.(\d+)$/);
    if (!match) return null;
    return [parseInt(match[1], 10), parseInt(match[2], 10), parseInt(match[3], 10)];
}

function compareSemver(a: string, b: string): number {
    const pa = parseSemver(a);
    const pb = parseSemver(b);
    if (!pa || !pb) return 0;
    for (let i = 0; i < 3; i++) {
        if (pa[i] !== pb[i]) return pa[i] - pb[i];
    }
    return 0;
}

function bumpPatch(v: string): string {
    const parsed = parseSemver(v);
    if (!parsed) throw new Error(`Versión SemVer inválida: ${v}`);
    return `${parsed[0]}.${parsed[1]}.${parsed[2] + 1}`;
}

function writeProjectVersion(versionName: string, versionCode: number): void {
    const gradlePath = join(root, "gradle.properties");
    const gradleRaw = readFileSync(gradlePath, "utf-8");
    const gradleNext = gradleRaw
        .replace(/^(lunafetch\.versionName=)\d+\.\d+\.\d+(\r?)$/m, `$1${versionName}$2`)
        .replace(/^(lunafetch\.versionCode=)\d+(\r?)$/m, `$1${versionCode}$2`);
    if (gradleNext !== gradleRaw) {
        writeFileSync(gradlePath, gradleNext, "utf-8");
    }

    const pkgPath = join(root, "package.json");
    const pkgRaw = readFileSync(pkgPath, "utf-8");
    const pkgNext = pkgRaw.replace(/("version"\s*:\s*)"[^"]+"/, `$1"${versionName}"`);
    if (pkgNext !== pkgRaw) {
        writeFileSync(pkgPath, pkgNext, "utf-8");
    }

    const appConfigPath = join(
        root,
        "composeApp",
        "src",
        "commonMain",
        "kotlin",
        "com",
        "biglexj",
        "lunafetch",
        "domain",
        "AppConfig.kt",
    );
    if (existsSync(appConfigPath)) {
        const appConfigRaw = readFileSync(appConfigPath, "utf-8");
        const appConfigNext = appConfigRaw.replace(
            /(const val APP_VERSION\s*=\s*)"[^"]+"/,
            `$1"${versionName}"`,
        );
        if (appConfigNext !== appConfigRaw) {
            writeFileSync(appConfigPath, appConfigNext, "utf-8");
        }
    }
}

function resolveAdbContext(): {
    adbPath: string | null;
    onlineSerials: string[];
    offlineSerials: string[];
    maxInstalledCode: number;
    maxInstalledVersion: string | null;
} {
    const candidates = [
        process.env.ANDROID_HOME ? join(process.env.ANDROID_HOME, "platform-tools", "adb.exe") : null,
        process.env.LOCALAPPDATA ? join(process.env.LOCALAPPDATA, "Android", "Sdk", "platform-tools", "adb.exe") : null,
    ].filter((p): p is string => Boolean(p && existsSync(p)));

    const adbPath = candidates[0] ?? (runCmdSync(["adb", "version"]).code === 0 ? "adb" : null);
    if (!adbPath) {
        return { adbPath: null, onlineSerials: [], offlineSerials: [], maxInstalledCode: 0, maxInstalledVersion: null };
    }

    const devicesRes = runCmdSync([adbPath, "devices"]);
    if (devicesRes.code !== 0) {
        return { adbPath, onlineSerials: [], offlineSerials: [], maxInstalledCode: 0, maxInstalledVersion: null };
    }

    const onlineSerials: string[] = [];
    const offlineSerials: string[] = [];
    for (const line of devicesRes.stdout.split(/\r?\n/).slice(1)) {
        const trimmed = line.trim();
        if (!trimmed) continue;
        const parts = trimmed.split(/\s+/);
        if (parts.length < 2) continue;
        if (parts[1] === "device") onlineSerials.push(parts[0]);
        else if (parts[1] === "offline") offlineSerials.push(parts[0]);
    }

    let maxInstalledCode = 0;
    let maxInstalledVersion: string | null = null;
    for (const serial of onlineSerials) {
        const dump = runCmdSync([adbPath, "-s", serial, "shell", "dumpsys", "package", "com.biglexj.lunafetch"]);
        if (dump.code !== 0) continue;
        const codeMatch = dump.stdout.match(/versionCode=(\d+)/);
        const nameMatch = dump.stdout.match(/versionName=([^\s]+)/);
        if (codeMatch) {
            const code = parseInt(codeMatch[1], 10);
            if (code > maxInstalledCode) maxInstalledCode = code;
        }
        if (nameMatch && parseSemver(nameMatch[1])) {
            if (!maxInstalledVersion || compareSemver(nameMatch[1], maxInstalledVersion) > 0) {
                maxInstalledVersion = nameMatch[1];
            }
        }
    }

    return { adbPath, onlineSerials, offlineSerials, maxInstalledCode, maxInstalledVersion };
}

function ensureDevVersionReady(checkAndroidDevice: boolean): {
    versionName: string;
    versionCode: number;
    preferredSerial?: string;
} {
    const initial = readGradleVersion();
    let versionName = initial.versionName;
    let versionCode = initial.versionCode;

    const tagsRes = runCmdSync(["git", "tag", "-l"]);
    const existingTags = new Set(
        tagsRes.stdout
            .split(/\r?\n/)
            .map((t) => t.trim())
            .filter(Boolean),
    );

    // Regla A: Si la versión actual ya fue publicada (tag vX.Y.Z existe), avanzar un parche.
    while (existingTags.has(`v${versionName}`)) {
        versionName = bumpPatch(versionName);
        versionCode += 1;
    }

    // Regla B: Si hay un dispositivo Android con un versionCode superior, evitar INSTALL_FAILED_VERSION_DOWNGRADE.
    let preferredSerial: string | undefined;
    if (checkAndroidDevice) {
        const adb = resolveAdbContext();
        if (adb.maxInstalledCode > versionCode) {
            versionCode = adb.maxInstalledCode + 1;
            if (
                adb.maxInstalledVersion &&
                parseSemver(adb.maxInstalledVersion) &&
                compareSemver(versionName, adb.maxInstalledVersion) <= 0
            ) {
                versionName = bumpPatch(adb.maxInstalledVersion);
                while (existingTags.has(`v${versionName}`)) {
                    versionName = bumpPatch(versionName);
                    versionCode += 1;
                }
            }
        }
        if (!process.env.ANDROID_SERIAL && adb.onlineSerials.length === 1 && adb.offlineSerials.length > 0) {
            preferredSerial = adb.onlineSerials[0];
        }
    }

    const pkgVersion = readJson(join(root, "package.json")).version;
    const appConfigPath = join(
        root,
        "composeApp",
        "src",
        "commonMain",
        "kotlin",
        "com",
        "biglexj",
        "lunafetch",
        "domain",
        "AppConfig.kt",
    );
    const appConfigMatch = existsSync(appConfigPath)
        ? readFileSync(appConfigPath, "utf-8").match(/const val APP_VERSION\s*=\s*"([^"]+)"/)
        : null;
    const appConfigVersion = appConfigMatch ? appConfigMatch[1] : versionName;

    if (
        versionName !== initial.versionName ||
        versionCode !== initial.versionCode ||
        pkgVersion !== versionName ||
        appConfigVersion !== versionName
    ) {
        writeProjectVersion(versionName, versionCode);
        console.log(`🔼 Versión sincronizada/avanzada automáticamente a v${versionName} (versionCode ${versionCode}).`);
    }

    return { versionName, versionCode, preferredSerial };
}

const appName = "Luna Fetch";
const repository = "biglexj/Luna---Fetch";

const help = `Luna Fetch: mise <dev|build|check|test|release|publish> [opciones]
  dev      Ejecutar en modo desarrollo (:composeApp:run).
  build    Compilar empaquetado de escritorio (:composeApp:packageExe) sin instalador.
  check    Compilar el código Kotlin (:composeApp:compileKotlinDesktop) sin generar artefactos.
  test     Ejecutar las pruebas unitarias (:composeApp:desktopTest).
  release  Generar instalador Inno Setup, APK y SHA256SUMS.txt en release/.
  publish  [github|all] Publicar en GitHub y sincronizar ficha en Aurora.
  --plan   Mostrar los comandos o el plan sin ejecutar acciones ni escribir.
  --check  Para publish: verificar requisitos locales y remotos sin escribir.

Ejemplos:
  mise dev
  mise dev --plan
  mise build --plan
  mise check --plan
  mise test --plan
  mise release --plan
  mise publish --plan
  mise publish github --plan
  mise publish --check
`;

async function handlePublish(args: string[]): Promise<number> {
    const appVersion = readGradleVersion().versionName;
    const isPlan = args.includes("--plan");
    const isCheck = args.includes("--check");
    const positional = args.filter((arg) => !arg.startsWith("-"));
    const channel = positional[0] ?? "all";

    if (!["all", "github"].includes(channel)) {
        throw new Error(`Canal desconocido: ${channel}. Usa 'github' o 'all'.`);
    }

    const effectiveChannels = channel === "github" ? ["GitHub Releases"] : ["GitHub Releases", "Aurora Web (biglexj.com)"];

    console.log(`\n=== Publicación: ${appName} v${appVersion} ===`);
    console.log(`Repositorio : ${repository}`);
    console.log(`Canales     : ${effectiveChannels.join(" + ")}`);

    if (isPlan) {
        console.log("\n[Plan de publicación]");
        console.log("1. Verificar que el repositorio esté en rama limpia y commit en remoto.");
        console.log(`2. Comprobar instalador local en release/: LunaFetch-Windows-${appVersion}.exe (o variante).`);
        console.log("3. Validar RELEASE_MESSAGE.md (notas de versión públicas sin secretos).");
        console.log(`4. Crear tag git v${appVersion} y GitHub Release vía gh.`);
        if (channel === "all") {
            console.log("5. Sincronizar metadatos y enlace de descarga en Aurora (https://www.biglexj.com).");
        } else {
            console.log("5. Sincronización con Aurora omitida (canal explícito: github).");
        }
        console.log("\n(--plan completado: no se realizaron cambios ni consultas de red)");
        return 0;
    }

    if (isCheck) {
        console.log("\n[Comprobación de preparación (--check)]");
        let hasErrors = false;

        // 1. Git status
        const gitStatus = runCmdSync(["git", "status", "--porcelain"]);
        if (gitStatus.stdout) {
            console.warn("⚠️  Aviso: El repositorio tiene cambios locales sin confirmar.");
        } else {
            console.log("✅ Árbol Git limpio.");
        }

        // 2. Git tag
        const tagCheck = runCmdSync(["git", "tag", "-l", `v${appVersion}`]);
        if (tagCheck.stdout.includes(`v${appVersion}`)) {
            console.warn(`⚠️  El tag v${appVersion} ya existe localmente.`);
        } else {
            console.log(`✅ Tag v${appVersion} libre localmente.`);
        }

        // 3. Artefactos en release/
        const releaseDir = join(root, "release");
        let foundInstaller: string | null = null;
        if (existsSync(releaseDir)) {
            const files = readdirSync(releaseDir);
            foundInstaller = files.find((f) => f.startsWith("LunaFetch") && f.endsWith(".exe")) ?? null;
        }

        if (foundInstaller) {
            const fullPath = join(releaseDir, foundInstaller);
            const st = statSync(fullPath);
            const hash = sha256(fullPath);
            console.log(`✅ Instalador presente: ${foundInstaller} (${(st.size / 1024 / 1024).toFixed(2)} MB)`);
            console.log(`   SHA-256: ${hash}`);
        } else {
            console.warn(`❌ Instalador no encontrado en release/LunaFetch-*.exe. Ejecuta 'mise release' antes de publicar.`);
            hasErrors = true;
        }

        // 4. Notas de versión
        const notesPath = join(root, "RELEASE_MESSAGE.md");
        if (existsSync(notesPath)) {
            console.log("✅ RELEASE_MESSAGE.md presente.");
        } else {
            console.warn("⚠️  RELEASE_MESSAGE.md no encontrado en la raíz.");
        }

        console.log("\n(--check completado: modo solo lectura sin escrituras)");
        return hasErrors ? 1 : 0;
    }

    console.error("\n❌ Publicación bloqueada: Requiere confirmación y autorización explícita para publicar en producción.");
    console.error("   Usa --plan para revisar los pasos previstos o --check para verificar el estado de los artefactos.");
    return 1;
}

export async function main(args = Bun.argv.slice(2)): Promise<number> {
    const [action, ...rest] = args;
    if (!action || action === "--help" || rest.includes("--help")) {
        console.log(help);
        return 0;
    }


    const isPlan = rest.includes("--plan");

    if (action === "dev") {
        const isAndroid = rest.some((arg) => arg.toLowerCase() === "android");
        const prep = !isPlan ? ensureDevVersionReady(isAndroid) : null;
        const cmd = isAndroid
            ? ["cmd", "/c", "gradlew.bat", ":composeApp:installDebug"]
            : ["cmd", "/c", "gradlew.bat", ":composeApp:run"];
        console.log(`dev ${appName} (${isAndroid ? "Android" : "Desktop"})\nDirectorio: ${root}\nComando: ${cmd.join(" ")}`);
        if (isPlan) return 0;
        const childEnv = prep?.preferredSerial
            ? { ...process.env, ANDROID_SERIAL: prep.preferredSerial }
            : process.env;
        const child = Bun.spawn(cmd, { cwd: root, env: childEnv, stdin: "inherit", stdout: "inherit", stderr: "inherit" });
        return (await child.exited) ?? 0;
    }

    if (action === "check") {
        const cmd = ["cmd", "/c", "gradlew.bat", ":composeApp:compileKotlinDesktop"];
        console.log(`check ${appName}\nDirectorio: ${root}\nComando: ${cmd.join(" ")}`);
        if (isPlan) return 0;
        const child = Bun.spawn(cmd, { cwd: root, stdin: "inherit", stdout: "inherit", stderr: "inherit" });
        return (await child.exited) ?? 0;
    }

    if (action === "test") {
        const cmd = ["cmd", "/c", "gradlew.bat", ":composeApp:desktopTest"];
        console.log(`test ${appName}\nDirectorio: ${root}\nComando: ${cmd.join(" ")}`);
        if (isPlan) return 0;
        const child = Bun.spawn(cmd, { cwd: root, stdin: "inherit", stdout: "inherit", stderr: "inherit" });
        return (await child.exited) ?? 0;
    }

    if (action === "build") {
        const isAndroid = rest.some((arg) => arg.toLowerCase() === "android");
        if (!isPlan) ensureDevVersionReady(isAndroid);
        const cmd = isAndroid
            ? ["cmd", "/c", "gradlew.bat", ":composeApp:assembleRelease"]
            : ["cmd", "/c", "gradlew.bat", ":composeApp:packageExe"];
        console.log(`build ${appName} (${isAndroid ? "Android" : "Desktop"})\nDirectorio: ${root}\nComando: ${cmd.join(" ")}`);
        if (isPlan) return 0;

        console.log(`\n==> Compilando ${isAndroid ? "APK de Android" : "ejecutable de escritorio"} Compose Multiplatform...`);
        const child = Bun.spawn(cmd, { cwd: root, stdin: "inherit", stdout: "inherit", stderr: "inherit" });
        return (await child.exited) ?? 0;
    }

    if (action === "release") {
        const psArgs = [
            "powershell", "-NoProfile", "-ExecutionPolicy", "Bypass",
            "-File", "./scripts/build/build-release.ps1", "-LocalOnly",
        ];
        console.log(`release ${appName}\nDirectorio: ${root}\nComando: ${psArgs.join(" ")}`);
        if (isPlan) return 0;

        const child = Bun.spawn(psArgs, { cwd: root, stdin: "inherit", stdout: "inherit", stderr: "inherit" });
        return (await child.exited) ?? 0;
    }

    if (action === "publish") {
        const appVersion = readGradleVersion().versionName;
        return publishRelease({
            slug: "luna-fetch",
            appName: "Luna Fetch",
            repository: "biglexj/Luna---Fetch",
            version: appVersion,
            versionCode: getVersionCode(),
            projectRoot: root,
            primaryAssetPattern: new RegExp(`^LunaFetch.*\\.exe$`, "i"),
            build: async (isPlan) => {
                const psArgs = ["powershell", "-NoProfile", "-ExecutionPolicy", "Bypass", "-File", "./scripts/build/build-release.ps1", "-LocalOnly"];
                if (isPlan) return 0;
                const child = Bun.spawn(psArgs, { cwd: root, stdin: "inherit", stdout: "inherit", stderr: "inherit" });
                return (await child.exited) ?? 0;
            }
        }, rest);
    }

    throw new Error(`Acción desconocida: ${action}. Usa mise dev, mise build, mise release o mise publish.`);
}

if (import.meta.main) {
    const args = process.env.MISE_TASK_NAME
        ? [process.env.MISE_TASK_NAME, ...Bun.argv.slice(2)]
        : Bun.argv.slice(2);
    try {
        process.exit(await main(args));
    } catch (err: any) {
        console.error(err?.message ?? err);
        process.exit(1);
    }
}
