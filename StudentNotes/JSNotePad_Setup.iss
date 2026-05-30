; ─────────────────────────────────────────────────────────────
;  JS NotePad  –  Inno Setup Script
;  Jayasubramani | Chip-X | JS SoftTools
; ─────────────────────────────────────────────────────────────

#define MyAppName      "JS NotePad"
#define MyAppVersion   "1.0.0"
#define MyAppExeName   "JSNotePad.exe"
#define MyAppPublisher "Jayasubramani | Chip-X | JS SoftTools"
#define MyAppURL       "mailto:jssofttoolproducts@gmail.com"

[Setup]
AppId={{JS-NOTEPAD-CHIPX-2026}}
AppName={#MyAppName}
AppVersion={#MyAppVersion}
AppPublisher={#MyAppPublisher}
AppPublisherURL={#MyAppURL}
AppSupportURL={#MyAppURL}
AppUpdatesURL={#MyAppURL}
DefaultDirName=C:\JS NotePad
DisableDirPage=no
DisableProgramGroupPage=yes
OutputDir=Output
OutputBaseFilename=JSNotePad_Setup_v1.0.0
SetupIconFile=logo.ico
Compression=lzma
SolidCompression=yes
WizardStyle=modern
PrivilegesRequired=admin
UninstallDisplayIcon={app}\logo.ico
UninstallDisplayName=JS NotePad

; ── BEFORE BUILD: run  mvn clean package  to generate the fat JAR
; ── Then use Launch4j (free) to wrap the JAR into JSNotePad.exe
; ── Place JSNotePad.exe in a  dist\  folder next to this .iss file

[Languages]
Name: "english"; MessagesFile: "compiler:Default.isl"

[Files]
; Main executable (wrapped JAR via Launch4j)
Source: "dist\{#MyAppExeName}"; DestDir: "{app}"; Flags: ignoreversion

; App icon
Source: "logo.ico";  DestDir: "{app}"; Flags: ignoreversion
Source: "logo.png";  DestDir: "{app}"; Flags: ignoreversion

; README
Source: "README.md"; DestDir: "{app}"; Flags: ignoreversion isreadme

[Icons]
Name: "{userdesktop}\JS NotePad";    Filename: "{app}\{#MyAppExeName}"; IconFilename: "{app}\logo.ico"
Name: "{userprograms}\JS NotePad";   Filename: "{app}\{#MyAppExeName}"; IconFilename: "{app}\logo.ico"
Name: "{userprograms}\Uninstall JS NotePad"; Filename: "{uninstallexe}"

[Run]
Filename: "{app}\{#MyAppExeName}"; Description: "Launch JS NotePad"; Flags: nowait postinstall skipifsilent

[UninstallDelete]
Type: filesandordirs; Name: "{userappdata}\JSNotePad"
