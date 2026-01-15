const fs = require('fs');
const path = require('path');
const { app, BrowserWindow, Menu } = require('electron');
const { execFile, exec } = require('child_process');

let mainWindow;
const setupScriptPath = path.join(__dirname, 'setup-firewall.bat');
const markerFilePath = path.join(app.getPath('userData'), 'firewall-setup-done.txt');

function ensureDirectoriesExist() {
  // Obtém o caminho para a pasta onde os dados do aplicativo serão armazenados
  const userDataPath = app.getPath('userData');

  // Caminhos das pastas bd e uploads
  const bdPath = path.join(userDataPath, 'bd');
  const uploadsPath = path.join(userDataPath, 'uploads');

  // Cria a pasta bd se não existir
  if (!fs.existsSync(bdPath)) {
    fs.mkdirSync(bdPath);
    console.log('Pasta bd criada com sucesso em:', bdPath);
  }

  // Cria a pasta uploads se não existir
  if (!fs.existsSync(uploadsPath)) {
    fs.mkdirSync(uploadsPath);
    console.log('Pasta uploads criada com sucesso em:', uploadsPath);
  }
}

function createWindow() {
  mainWindow = new BrowserWindow({
    width: 1480,
    height: 990,
    title: "Metal Fast",
    webPreferences: {
      nodeIntegration: true,
      contextIsolation: false
    },
    icon: path.join(__dirname, 'icon.ico')
  });

 //Menu.setApplicationMenu(null);

  mainWindow.webContents.on('did-finish-load', () => {
    mainWindow.setTitle("Metal Fast");
  });

  mainWindow.loadFile('home.html');
  mainWindow.maximize();

  mainWindow.on('closed', function () {
    mainWindow = null;
  });
}

function startBackendWithDelay() {
  // Garante que as pastas bd e uploads existam
  ensureDirectoriesExist();

 /* // Inicializa o backend
  const runBackendAsAdminPath = path.join(__dirname, 'runBackendAsAdmin.bat');
  execFile(runBackendAsAdminPath, (err, stdout, stderr) => {
    if (err) {
      console.error(`Erro ao iniciar o back-end: ${err}`);
      return;
    }
    console.log(`Back-end iniciado: ${stdout}`);
  });
*/
  // Cria a janela após 2 segundos
  setTimeout(() => {
    createWindow();
  }, 8000);

  // Executa o script de configuração se ainda não tiver sido executado
  if (!fs.existsSync(markerFilePath)) {
    execFile(setupScriptPath, (err, stdout, stderr) => {
      if (err) {
        console.error(`Erro ao executar o script de configuração: ${err}`);
        return;
      }
      console.log(`Script de configuração executado: ${stdout}`);
      fs.writeFileSync(markerFilePath, 'Setup completed');
    });
  }
}

let hasErrorOccurred = false; // Flag para garantir que o erro seja registrado apenas uma vez

function stopBackend() {
  // Define o caminho para o script batch
  const batchPath = path.join(__dirname, 'stopBackEndScript.bat');

  // Tenta enviar uma solicitação POST para o endpoint de encerramento do backend
  fetch('http://localhost:8080/admin/shutdown', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
  })
  .then(response => {
    if (!response.ok) {
      throw new Error(`Erro na resposta do backend: ${response.statusText}`);
    }
    return response.text();
  })
  .then(data => {
    console.log('Resposta do backend:', data);
  })
  .catch((error) => {
    // Verifica se o erro já foi registrado
    if (!hasErrorOccurred) {
      console.error('Erro ao enviar a solicitação de encerramento:', error.message);
      hasErrorOccurred = true; // Marca que o erro ocorreu
    }
    process.exit(0);
  })
  .finally(() => {
    // Executa o script batch independentemente do resultado da solicitação
    exec(`cmd.exe /c "${batchPath}"`, (error, stdout, stderr) => {
      if (error) {
        console.error(`Erro ao executar o script batch: ${error.message}`);
        return;
      }
      if (stderr) {
        console.error(`Erro no script batch: ${stderr}`);
        return;
      }
      console.log('Script batch executado com sucesso.');

      // Encerra a aplicação após a execução do script batch
      process.exit(0);
    });
  });
}



app.on('before-quit', (event) => {
  event.preventDefault();
  stopBackend();
  setTimeout(() => {
    app.quit();
  }, 3000);
});

app.on('ready', startBackendWithDelay);

app.on('window-all-closed', function () {
  if (process.platform !== 'darwin') {
    stopBackend();
    app.quit();
  }
});

app.on('activate', function () {
  if (mainWindow === null) {
    startBackendWithDelay();
  }
});