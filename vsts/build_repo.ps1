./vsts/determine_tests_to_run.ps1

$targetBranch = ($env:TARGET_BRANCH)
$isPullRequestBuild = "true";
if (($env:TARGET_BRANCH).toLower().Contains("system.pullrequest.targetbranch"))
{
    Write-Host "Not a pull request build, will run all tests"
    $isPullRequestBuild = "false";
}
else
{
    Write-Host "Pull request build detected"
}

$javaHomeVariable = "JAVA_HOME_$($env:JAVA_VERSION)_X64"
$javaHome = [Environment]::GetEnvironmentVariable($javaHomeVariable)
if ([string]::IsNullOrWhiteSpace($javaHome))
{
    Write-Error "No JDK installation configured in $javaHomeVariable"
    exit 1
}
$env:JAVA_HOME = $javaHome

$mavenArguments = @(
    "install",
    "-DskipUnitTests=false",
    "-DskipTests=false",
    "-Dmaven.test.skip=false",
    "-T", "2C",
    "--batch-mode", "-q"
)

if ($env:JAVA_VERSION -eq "8" -and $isPullRequestBuild -eq "true")
{
    Write-Host "Skipping e2e tests for Java 8 during a pull request build"
    $mavenArguments += "-DskipIntegrationTests"
}
else
{
    $mavenArguments += @(
        "-DRUN_PROVISIONING_TESTS=$Env:runProvisioningTests",
        "-DRUN_DIGITAL_TESTS=$Env:runDigitalTwinTests",
        "-DRUN_IOTHUB_TESTS=$Env:runIotHubTests",
        "-DIS_PULL_REQUEST=$isPullRequestBuild"
    )
}

if ([int]$env:JAVA_VERSION -ge 17)
{
    $mavenArguments += "-Dmaven.javadoc.skip=true"
}

mvn @mavenArguments
exit $LASTEXITCODE
