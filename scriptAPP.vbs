Set WshShell = CreateObject("WScript.Shell")
Set FSO = CreateObject("Scripting.FileSystemObject")

' Obter o diretório atual do script
CurrentDir = FSO.GetParentFolderName(WScript.ScriptFullName)

' Caminho do script VBS que será iniciado
VBSPath = FSO.BuildPath(CurrentDir, "scriptAPP.vbs")

' Caminho do ícone .ico
IconPath = FSO.BuildPath(CurrentDir, "stock\notas\Logo\icon.ico")

' Criar o atalho no diretório atual
Set Atalho = WshShell.CreateShortcut(FSO.BuildPath(CurrentDir, "MetalFast.lnk"))
Atalho.TargetPath = "wscript.exe" ' Usar wscript.exe para executar o VBS
Atalho.Arguments = """" & VBSPath & """" ' Argumentos para o VBS
Atalho.WorkingDirectory = CurrentDir ' Diretório de trabalho
Atalho.WindowStyle = 7 ' Executa de forma oculta
Atalho.IconLocation = IconPath ' Caminho do ícone .ico
Atalho.Save

' Caminho base da aplicação (assumimos que o script está em um subdiretório da pasta StockAPI)
BaseDir = FSO.BuildPath(CurrentDir, "..\StockAPI")

' Caminho do backend
BackendDir = FSO.BuildPath(BaseDir, "stock\stock")


' Caminho do frontend
FrontendDir = FSO.BuildPath(BaseDir, "StockManagementApp")

' Caminho do script Batch para parar o processo
BatchPath = FSO.BuildPath(CurrentDir, "stopBackEndScript.bat")

' Iniciar o backend (Spring Boot) sem mostrar a janela do CMD
WshShell.Run "cmd.exe /c cd /d " & BackendDir & " && mvn spring-boot:run -Dspring-boot.run.profiles=prod -DskipTests", 0, False

' Aguardar o backend iniciar (tempo ajustável)
WScript.Sleep 2000 ' 

' Iniciar o frontend (Electron) e obter o PID do processo sem mostrar a janela do CMD
WshShell.Run "cmd.exe /c cd /d " & FrontendDir & " && npm start", 0, False

' Monitorar se o processo frontend está ativo sem abrir janela de terminal
Dim tempFilePath
tempFilePath = FSO.GetSpecialFolder(2) & "\process_check.txt"

Do
    ' Executar o comando para verificar o status do processo e redirecionar a saída para um arquivo temporário
    WshShell.Run "cmd.exe /c tasklist /FI ""IMAGENAME eq node.exe"" > """ & tempFilePath & """", 0, True
    
    ' Ler o arquivo temporário para verificar se o processo está em execução
    Set tempFile = FSO.OpenTextFile(tempFilePath, 1)
    Dim isFrontendRunning
    isFrontendRunning = False
    
    Do While Not tempFile.AtEndOfStream
        line = tempFile.ReadLine
        If InStr(line, "node.exe") > 0 Then
            isFrontendRunning = True
            Exit Do
        End If
    Loop
    
    tempFile.Close
    
    If Not isFrontendRunning Then
        Exit Do
    End If
    
    WScript.Sleep 5000 ' Aguardar 5 segundos antes de verificar novamente
Loop

' Após o fechamento do frontend, parar o processo na porta 8080
WshShell.Run "cmd.exe /c " & BatchPath, 0, True
