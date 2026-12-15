@ECHO OFF
SETLOCAL

SET "WRAPPER_JAR=%~dp0.mvn\wrapper\maven-wrapper.jar"
SET "WRAPPER_PROPERTIES=%~dp0.mvn\wrapper\maven-wrapper.properties"
SET "WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain"

IF NOT EXIST "%WRAPPER_JAR%" (
    ECHO Downloading Maven wrapper jar...
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$url = (Select-String -Path '%WRAPPER_PROPERTIES%' -Pattern 'wrapperUrl=(.*)').Matches.Groups[1].Value; (New-Object Net.WebClient).DownloadFile($url, '%WRAPPER_JAR%')"
)

IF "%JAVA_HOME%"=="" (
    SET "JAVACMD=java"
) ELSE (
    SET "JAVACMD=%JAVA_HOME%\bin\java.exe"
)

"%JAVACMD%" -classpath "%WRAPPER_JAR%" "-Dmaven.multiModuleProjectDirectory=%~dp0" %WRAPPER_LAUNCHER% %*

ENDLOCAL