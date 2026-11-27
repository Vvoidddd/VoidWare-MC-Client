#ifndef BundleDir
  #error BundleDir must point to the prepared payload
#endif
[Setup]
AppId=VoidWareInstaller
AppName=VoidWare
AppVersion=0.1.0
AppVerName=VoidWare for Minecraft 1.21.11
AppPublisher=VoidWare
DefaultDirName={code:DefaultMinecraftDirectory}
DisableProgramGroupPage=yes
PrivilegesRequired=lowest
Uninstallable=no
DirExistsWarning=no
OutputDir=..\build\installer
OutputBaseFilename=VoidWare-Setup-windows-x64
Compression=lzma2
SolidCompression=yes
WizardStyle=modern dark
WizardSizePercent=115
WizardImageFile={#BundleDir}\wizard.png
WizardSmallImageFile={#BundleDir}\voidware-icon.png
SetupIconFile={#BundleDir}\voidware.ico
WizardImageStretch=yes
WizardImageBackColor=#15121e
DisableWelcomePage=no
DisableDirPage=no
UsePreviousAppDir=no
ArchitecturesAllowed=x64compatible
InfoAfterFile=README.txt
SetupLogging=yes

[Files]
Source: "Detect.ps1"; Flags: dontcopy
Source: "{#BundleDir}\*"; DestDir: "{tmp}\VoidWarePayload"; Flags: recursesubdirs createallsubdirs deleteafterinstall

[Messages]
WelcomeLabel1=Your world. Your way.
WelcomeLabel2=Welcome to VoidWare.%n%nSetup finds Minecraft and adds a dedicated VoidWare installation with its own icon, Fabric Loader, Fabric API, and Mod Menu.%n%nYour existing worlds and installations stay separate.%n%nClose Minecraft Launcher before continuing. An Internet connection is required.
SelectDirLabel3=Confirm your Minecraft folder, or Browse to a custom location. VoidWare gets its own game directory inside it.
FinishedLabel=VoidWare is ready.%n%nOpen Minecraft Launcher, select your new VoidWare installation, and press Play. If the launcher is not installed yet, install the official Minecraft Launcher and sign in with your Java Edition account.%n%nRight Shift opens or closes your menu. Escape goes back.

[Code]
var
  NamePage: TInputQueryWizardPage;
  DetectionLabel: TNewStaticText;
  DetectedLocations: TNewComboBox;
  NameLocation: String;

function DefaultMinecraftDirectory(Param: String): String;
begin
  { Match Fabric's APPDATA lookup, including redirected environments. }
  Result := GetEnv('APPDATA');
  if Result = '' then Result := ExpandConstant('{userappdata}');
  Result := AddBackslash(Result) + '.minecraft';
end;

procedure PrefillInstallationName;
var
  Arguments, OutputPath: String;
  Names: TArrayOfString;
  ResultCode: Integer;
begin
  if ExpandConstant('{param:PROFILENAME|}') <> '' then Exit;
  if NameLocation = WizardDirValue then Exit;
  NameLocation := WizardDirValue;
  NamePage.Values[0] := 'VoidWare 1.21.11';
  OutputPath := ExpandConstant('{tmp}\voidware-profile-name.txt');
  Arguments := '-NoProfile -ExecutionPolicy Bypass -File "' + ExpandConstant('{tmp}\Detect.ps1') +
    '" -NameForDirectory "' + WizardDirValue + '" -OutputFile "' + OutputPath + '"';
  if Exec(ExpandConstant('{sys}\WindowsPowerShell\v1.0\powershell.exe'), Arguments, '', SW_HIDE, ewWaitUntilTerminated, ResultCode) then
    if (ResultCode = 0) and LoadStringsFromFile(OutputPath, Names) then
      if GetArrayLength(Names) > 0 then NamePage.Values[0] := Names[0];
end;

procedure SelectDetectedLocation(Sender: TObject);
begin
  WizardForm.DirEdit.Text := DetectedLocations.Text;
end;

procedure InitializeWizard;
var
  ResultCode, I: Integer;
  Candidates: TArrayOfString;
  OutputPath, Arguments, RequestedDir: String;
begin
  NamePage := CreateInputQueryPage(wpSelectDir, 'Make it yours',
    'A dedicated installation in Minecraft Launcher',
    'Choose the name you will see beside the VoidWare icon. Reinstalling updates the same installation instead of creating duplicates.');
  NamePage.Add('Installation name:', False);
  NamePage.Values[0] := ExpandConstant('{param:PROFILENAME|VoidWare 1.21.11}');
  DetectionLabel := TNewStaticText.Create(WizardForm);
  DetectionLabel.Parent := WizardForm.SelectDirPage;
  DetectionLabel.Left := WizardForm.DirEdit.Left;
  DetectionLabel.Top := WizardForm.DirEdit.Top + WizardForm.DirEdit.Height + ScaleY(18);
  DetectionLabel.Width := WizardForm.DirEdit.Width;
  DetectionLabel.Height := ScaleY(65);
  DetectionLabel.AutoSize := False;
  DetectionLabel.WordWrap := True;
  DetectionLabel.Caption := 'No existing launcher data was detected. You can use this standard location to create a new installation, or browse to your Minecraft folder.';
  ExtractTemporaryFile('Detect.ps1');
  OutputPath := ExpandConstant('{tmp}\voidware-detected.txt');
  Arguments := '-NoProfile -ExecutionPolicy Bypass -File "' + ExpandConstant('{tmp}\Detect.ps1') + '" -OutputFile "' + OutputPath + '"';
  RequestedDir := ExpandConstant('{param:DIR|}');
  if Exec(ExpandConstant('{sys}\WindowsPowerShell\v1.0\powershell.exe'), Arguments, '', SW_HIDE, ewWaitUntilTerminated, ResultCode) then
    if (ResultCode = 0) and LoadStringsFromFile(OutputPath, Candidates) then
      if GetArrayLength(Candidates) > 0 then begin
        if RequestedDir = '' then WizardForm.DirEdit.Text := Candidates[0];
        DetectionLabel.Caption := 'Minecraft detected. Setup supports both the Microsoft Store and desktop Minecraft Launcher. Confirm your preferred location below.';
        if GetArrayLength(Candidates) > 1 then begin
          DetectionLabel.Caption := 'Multiple Minecraft locations found. Choose one below, or use Browse for another folder.';
          DetectedLocations := TNewComboBox.Create(WizardForm);
          DetectedLocations.Parent := WizardForm.SelectDirPage;
          DetectedLocations.Left := WizardForm.DirEdit.Left;
          DetectedLocations.Top := DetectionLabel.Top + ScaleY(48);
          DetectedLocations.Width := WizardForm.DirEdit.Width;
          DetectedLocations.Style := csDropDownList;
          for I := 0 to GetArrayLength(Candidates) - 1 do DetectedLocations.Items.Add(Candidates[I]);
          DetectedLocations.ItemIndex := 0;
          DetectedLocations.OnChange := @SelectDetectedLocation;
        end;
      end;
  if RequestedDir <> '' then WizardForm.DirEdit.Text := RequestedDir;
  PrefillInstallationName;
end;

function NextButtonClick(CurPageID: Integer): Boolean;
var
  Name: String;
  I: Integer;
begin
  Result := True;
  if CurPageID = wpSelectDir then PrefillInstallationName;
  if CurPageID = NamePage.ID then begin
    Name := Trim(NamePage.Values[0]);
    Result := (Length(Name) > 0) and (Length(Name) <= 48);
    for I := 1 to Length(Name) do
      if (Ord(Name[I]) < 32) or (Pos(Name[I], '"<>|\') > 0) then Result := False;
    if not Result then MsgBox('Use 1-48 characters without quotes, <, >, | or backslashes.', mbError, MB_OK)
    else NamePage.Values[0] := Name;
  end;
end;

function UpdateReadyMemo(Space, NewLine, MemoUserInfoInfo, MemoDirInfo, MemoTypeInfo, MemoComponentsInfo, MemoGroupInfo, MemoTasksInfo: String): String;
begin
  Result := 'YOUR VOIDWARE INSTALLATION' + NewLine + NewLine +
    'Launcher name: ' + NamePage.Values[0] + NewLine +
    'Minecraft folder: ' + WizardDirValue + NewLine +
    'Game directory: ' + AddBackslash(WizardDirValue) + 'voidware' + NewLine + NewLine +
    'Included: VoidWare, Fabric Loader, Fabric API, Mod Menu, and Text Placeholder API.' + NewLine + NewLine +
    'Existing launcher profiles and settings are preserved. Replaced VoidWare files are backed up automatically.';
end;

procedure CurStepChanged(CurStep: TSetupStep);
var
  ResultCode: Integer;
  Arguments, ErrorPath: String;
  ErrorLines: TArrayOfString;
begin
  if CurStep = ssPostInstall then begin
    WizardForm.StatusLabel.Caption := 'Installing Fabric and configuring your VoidWare installation...';
    ErrorPath := ExpandConstant('{tmp}\voidware-install-error.txt');
    Arguments := '-NoProfile -ExecutionPolicy Bypass -File "' + ExpandConstant('{tmp}\VoidWarePayload\Run-Install.ps1') + '" -MinecraftDirectory "' + ExpandConstant('{app}') + '" -ProfileName "' + NamePage.Values[0] + '" -ErrorFile "' + ErrorPath + '"';
    if not Exec(ExpandConstant('{sys}\WindowsPowerShell\v1.0\powershell.exe'), Arguments, '', SW_HIDE, ewWaitUntilTerminated, ResultCode) then
      RaiseException('Could not start installation. See the setup log.');
    if ResultCode <> 0 then begin
      if LoadStringsFromFile(ErrorPath, ErrorLines) then
        if GetArrayLength(ErrorLines) > 0 then RaiseException('VoidWare could not finish: ' + ErrorLines[0]);
      RaiseException('Installation failed. Close Minecraft Launcher and check your Internet connection. Backups and Fabric logs are inside the chosen folder: voidware\installer-backups.');
    end;
  end;
end;

procedure CurPageChanged(CurPageID: Integer);
begin
  if CurPageID = wpFinished then
    WizardForm.FinishedLabel.Caption := 'Installed: ' + NamePage.Values[0] + #13#10#13#10 +
      'Open Minecraft Launcher, select this name beside the VoidWare icon, and press Play.' + #13#10#13#10 +
      'Right Shift opens or closes your menu. Escape goes back.' + #13#10#13#10 +
      'Your game files: ' + ExpandConstant('{app}\voidware');
end;
