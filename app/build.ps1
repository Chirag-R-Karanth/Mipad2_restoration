param([string]$Tools = "$env:TEMP\Satyavan-USB")
$ErrorActionPreference = "Stop"
$env:JAVA_HOME = "$Tools\jdk-17.0.21.1+2"
$env:Path = "$env:JAVA_HOME\bin;$Tools\android-14;$env:Path"
$jar = "$Tools\android-5.1.1\android.jar"
function Invoke-BuildTool {
    $program, $options = $args
    & $program @options
    if ($LASTEXITCODE) { throw "$program failed" }
}
Push-Location (Split-Path $PSScriptRoot)
try {
    $out = New-Item -ItemType Directory -Path "app/build/$([guid]::NewGuid())" -Force
    $classes = New-Item -ItemType Directory "$out/classes"
    $sources = Get-ChildItem app,modules -Recurse -Filter *.java
    Invoke-BuildTool javac -encoding UTF-8 --release 8 -classpath $jar -d $classes @($sources.FullName)
    Invoke-BuildTool jar cf "$out/code.jar" -C $classes .
    Invoke-BuildTool java -cp "$Tools/android-14/lib/d8.jar" com.android.tools.r8.D8 --min-api 22 --lib $jar --output $out "$out/code.jar"
    Invoke-BuildTool aapt package -M app/AndroidManifest.xml -I $jar -F "$out/base.apk"
    Push-Location $out
    try {
        Invoke-BuildTool aapt add base.apk classes.dex
        Invoke-BuildTool zipalign -f 4 base.apk aligned.apk
        $key = "$Tools/prototype.jks"
        if (!(Test-Path $key)) {
            Invoke-BuildTool keytool -genkeypair -alias prototype -keystore $key -storepass android -keypass android -dname CN=Prototype -keyalg RSA -validity 3650
        }
        $signer = "$Tools/android-14/lib/apksigner.jar"
        Invoke-BuildTool java -jar $signer sign --ks $key --ks-pass pass:android --out satyavan.apk aligned.apk
        Invoke-BuildTool java -jar $signer verify --verbose satyavan.apk
        Invoke-BuildTool aapt dump badging satyavan.apk
        Write-Output "$out\satyavan.apk"
    } finally { Pop-Location }
} finally { Pop-Location }
