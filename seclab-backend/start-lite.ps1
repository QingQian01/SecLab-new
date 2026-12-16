# Run only the shared JVM. Do not start Docker or alter the local MySQL service.
$ErrorActionPreference = 'Stop'
foreach ($name in 'MYSQL_USER','MYSQL_PASSWORD','USER_SERVICE_JWT_SECRET') {
    if ([string]::IsNullOrWhiteSpace([Environment]::GetEnvironmentVariable($name))) {
        throw "Missing $name. See lite/README.md."
    }
}
if (-not $env:GRADLE_USER_HOME -and (Test-Path 'D:\30444\DevData')) {
    $env:GRADLE_USER_HOME = 'D:\30444\DevData\.gradle'
}
$lite = Join-Path $PSScriptRoot 'lite'
& (Join-Path $PSScriptRoot 'gradlew.bat') -p $lite --max-workers=2 bootJar
if ($LASTEXITCODE -ne 0) { throw "Gradle build failed ($LASTEXITCODE)" }
# Use the same storage root as the standalone services unless the caller overrides it.
if (-not $env:IMAGE_UPLOAD_DIR) { $env:IMAGE_UPLOAD_DIR = Join-Path $PSScriptRoot 'image-service/uploads/images' }
if (-not $env:LAB_PACKAGE_STORAGE_DIR) { $env:LAB_PACKAGE_STORAGE_DIR = Join-Path $PSScriptRoot 'experiment-module-service/lab-packages' }
& java -Xms64m -Xmx320m '-XX:+UseSerialGC' -jar (Join-Path $lite 'build/libs/seclab-lite.jar')
exit $LASTEXITCODE
