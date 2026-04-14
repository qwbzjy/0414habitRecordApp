@echo off
echo Downloading gradle-wrapper.jar from Maven Central...
powershell -Command "& {Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/gradle/gradle-wrapper/8.2/gradle-wrapper-8.2.jar' -OutFile 'gradle\wrapper\gradle-wrapper.jar'}"
if exist "gradle\wrapper\gradle-wrapper.jar" (
    echo Success! gradle-wrapper.jar downloaded.
) else (
    echo Failed to download. Please check your internet connection.
)
pause
