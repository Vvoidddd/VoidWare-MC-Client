#ifndef BundleDir
  #error BundleDir must point to the prepared payload
#endif
[Setup]
AppId=VoidWareInstaller
AppName=VoidWare
AppVersion=0.1.0
AppPublisher=VoidWare
DefaultDirName={userappdata}\.minecraft
DisableProgramGroupPage=yes
PrivilegesRequired=lowest
Uninstallable=no
DirExistsWarning=no
OutputDir=..\build\installer
OutputBaseFilename=VoidWare-Setup-windows-x64
Compression=lzma2
SolidCompression=yes
WizardStyle=modern
ArchitecturesAllowed=x64compatible
InfoBeforeFile=README.txt
SetupLogging=yes

[Files]
Source: "{#BundleDir}\*"; DestDir: "{tmp}\VoidWarePayload"; Flags: recursesubdirs createallsubdirs deleteafterinstall

[Messages]
SelectDirLabel3=Select the official Minecraft Launcher's .minecraft folder. A separate VoidWare game directory will be created inside it.
FinishedLabel=VoidWare installation finished. Open Minecraft Launcher, select VoidWare 1.21.11, and press Play. Press Right Shift in-game to open VoidWare.

[Code]
procedure CurStepChanged(CurStep: TSetupStep);
var
  ResultCode: Integer;
  Arguments: String;
begin
  if CurStep = ssPostInstall then begin
    Arguments := '-NoProfile -ExecutionPolicy Bypass -File "' + ExpandConstant('{tmp}\VoidWarePayload\Install.ps1') + '" -MinecraftDirectory "' + ExpandConstant('{app}') + '"';
    if not Exec(ExpandConstant('{sys}\WindowsPowerShell\v1.0\powershell.exe'), Arguments, '', SW_HIDE, ewWaitUntilTerminated, ResultCode) then
      RaiseException('Could not start installation. See the setup log.');
    if ResultCode <> 0 then
      RaiseException('Installation failed. Close Minecraft and its launcher, verify the chosen launcher folder and Internet connection. Logs/backups: .minecraft\voidware\installer-backups.');
  end;
end;
