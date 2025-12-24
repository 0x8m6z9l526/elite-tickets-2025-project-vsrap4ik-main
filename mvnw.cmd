@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM    https://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@REM ----------------------------------------------------------------------------

@REM ----------------------------------------------------------------------------
@REM Apache Maven Wrapper startup batch script, version 3.3.2
@REM ----------------------------------------------------------------------------

@IF "%__MVNW_ARG0_NAME__%"=="" (SET __MVNW_ARG0_NAME__=%~nx0)
@SET __MVNW_CMD__=
@SET __MVNW_ERROR__=
@SET __MVNW_PSMODULEP_SAVE__=%PSModulePath%
@SET PSModulePath=
@FOR /F "usebackq tokens=1* delims==" %%A IN (`powershell -noprofile "& {$scriptDir='%~dp0teleobiettivo'; $env:__MVNW_SCRIPT__=(Get-ChildItem -Path $scriptDir -File -Filter 'mvnw' -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty FullName); if($env:__MVNW_SCRIPT__){exit 0}; exit 1}"`) DO @IF NOT "%%A"=="" (SET __MVNW_CMD__=%%A)
@SET PSModulePath=%__MVNW_PSMODULEP_SAVE__%
@SET __MVNW_PSMODULEP_SAVE__=

@SET MVNW_VERBOSE=false
@IF NOT "%MVNW_VERBOSE%"=="true" GOTO :skipVerbose
@ECHO [DEBUG] In %__MVNW_ARG0_NAME__%
@ECHO [DEBUG] Cwd: %cd%
@ECHO [DEBUG] M2 Home: %M2_HOME%
@ECHO [DEBUG] Maven Home: %MAVEN_HOME%
:skipVerbose

@REM Extension to allow automatically downloading the maven-wrapper.jar from Maven-central
@REM This allows using the maven wrapper in projects that prohibit checking in binary data.
SET WRAPPER_JAR="%~dp0\.mvn\wrapper\maven-wrapper.jar"
SET WRAPPER_URL="https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.3.2/maven-wrapper-3.3.2.jar"

@REM Check if the maven wrapper jar exists
@IF EXIST %WRAPPER_JAR% GOTO :runWrapper

@ECHO Downloading maven-wrapper.jar...
@REM Download the maven-wrapper.jar
powershell -Command "(New-Object Net.WebClient).DownloadFile('%WRAPPER_URL:"=%', '%WRAPPER_JAR:"=%')"
IF ERRORLEVEL 1 GOTO :downloadError
GOTO :runWrapper

:downloadError
@ECHO Error downloading maven-wrapper.jar
@GOTO :error

:runWrapper
@REM Run the Maven Wrapper
SET WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain
SET "MAVEN_PROJECTBASEDIR=%~dp0"
SET "MAVEN_PROJECTBASEDIR=%MAVEN_PROJECTBASEDIR:~0,-1%"
"%JAVA_HOME%\bin\java.exe" "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" -cp %WRAPPER_JAR% %WRAPPER_LAUNCHER% %*
IF ERRORLEVEL 1 GOTO :error
GOTO :end

:error
SET ERROR_CODE=1

:end
@EXIT /B %ERROR_CODE%
