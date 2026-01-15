const { default: axios } = require("axios");

const baseURL = 'http://localhost:8080/api/products';
const clientURL = 'http://localhost:8080/api/clients';

document.addEventListener('DOMContentLoaded', async () => {
  const urlParams = new URLSearchParams(window.location.search);
  const productId = urlParams.get('id');

  if (!productId) {
    alert('Falta o ID!');
    return;
  }

  try {
    const productResponse = await axios.get(`${baseURL}/${productId}`);

    if (productResponse.status === 200) {
      const product = productResponse.data;
      displayProductDetails(product);
      displayProductPhotos(product.photoUrls);

      const historyResponse = await axios.get(`${baseURL}/${productId}/history`);
      if (historyResponse.status === 200) {
        displayProductHistory(historyResponse.data);
      } else {
        document.getElementById('product-history').innerHTML = '<p>Não há histórico disponível</p>';
      }
    } else {
      alert('Produto não encontrado!');
    }
  } catch (error) {
    console.error('Erro ao buscar detalhes do produto:', error);
  }
});

let currentProduct = null;
function displayProductDetails(product) {
  const productDetailsContainer = document.getElementById('product-details');
  currentProduct = product;
  
  window.currentValuePerUnit = product.valuePerUnit;
  window.currentUnitOfMeasure = product.unitOfMeasure;

  // Ajustar a exibição da quantidade e quantidade mínima com base na unidade de medida
  const quantityText = product.unitOfMeasure === 'meter'
    ? `${product.quantity} metros`
    : product.unitOfMeasure === 'milimetro'
      ? `${product.quantity} milímetros`
      : product.unitOfMeasure === 'centimetro'
        ? `${product.quantity} centímetros`
        : `${product.quantity} unidades`;

  const minimumQuantityText = product.unitOfMeasure === 'meter'
    ? `${product.minimumQuantity} metros`
    : product.unitOfMeasure === 'milimetro'
      ? `${product.minimumQuantity} milímetros`
      : product.unitOfMeasure === 'centimetro'
        ? `${product.minimumQuantity} centímetros`
        : `${product.minimumQuantity} unidades`;

  const valueText = product.unitOfMeasure === 'meter'
    ? `Valor por metro: ${product.valuePerUnit} €`
    : product.unitOfMeasure === 'milimetro'
      ? `Valor por milímetro: ${product.valuePerUnit} €`
      : product.unitOfMeasure === 'centimetro'
        ? `Valor por centímetro: ${product.valuePerUnit} €`
        : `Valor por unidade: ${product.valuePerUnit} €`;

  // Calcular o valor total
  const totalValue = (product.valuePerUnit * product.quantity).toFixed(2);
  const totalValueText = `Valor Total do Produto em Stock: ${totalValue} €`;

  productDetailsContainer.innerHTML = `
    <h2>${product.name}</h2>
    <p><i class="fas fa-barcode"></i> Número de Série: ${product.serialNumber}</p>
    <p><i class="fas fa-box"></i> Quantidade: ${quantityText}</p>
    <p><i class="fas fa-building"></i> Empresa: ${product.company}</p>
    <p><i class="fas fa-exclamation-triangle"></i> Quantidade Mínima: ${minimumQuantityText}</p>
    <p><i ></i>${valueText}</p>
    <p><i ></i>${totalValueText}</p> <!-- Exibe o valor total -->
    <button onclick="openModal('${product.id}', 'increase')">Aumentar Stock</button>
    <button onclick="openModal('${product.id}', 'decrease')">Diminuir Stock</button>
    <button onclick="openMinimumQuantityModal('increase')">Aumentar Quantidade Mínima</button>
    <button onclick="openMinimumQuantityModal('decrease')">Diminuir Quantidade Mínima</button>
    <button onclick="openAdminPasswordModal('${product.id}')">Eliminar Produto</button>
    <button onclick="openEmailModal('${product.id}')">Enviar por E-mail</button> <!-- Novo botão -->
  `;
}

function openEmailModal(productId) {
  // Exibir o modal de envio de e-mail
  document.getElementById('emailModal').style.display = 'block';
  window.currentProductId = productId;
  if (currentProduct.photoUrls.length > 0) {
    window.currentPhoto = currentProduct.photoUrls[0];
    console.log(window.currentPhoto);
  } else {
    window.currentPhoto = '';
    console.log(window.currentPhoto);
    console.log(currentProduct);
    console.log(currentProduct.unitOfMeasure);
    console.log(currentProduct.valuePerUnit);
  }
}

function closeEmailModal() {
  // Esconder o modal de envio de e-mail
  document.getElementById('emailModal').style.display = 'none';
}

async function submitEmail() {
  const clientsResponse = await axios.get(clientURL);
  const client = clientsResponse.data[0];
  let clientEmail = "\nMeu email: " + client.email;

  if (client.hasNif) {
    clientEmail = clientEmail + "\nNIF: " + client.nif;
  } else {
    clientEmail = clientEmail + "\nContato telefonico: " + client.numberPhone;
  }


  let quantityToDispatch = document.getElementById('quantityToDispatch').value;

  // Validação do email e quantidade
  if (!clientEmail || !clientEmail.includes('@')) {
    displayError('Por favor, insira um e-mail válido.');
    return;
  }


  quantityToDispatch = parseFloat(quantityToDispatch);
  let valueToDispatch = quantityToDispatch * currentProduct.valuePerUnit;

  if (isNaN(quantityToDispatch) || quantityToDispatch <= 0) {
    displayError('Por favor, insira uma quantidade válida.');
    return;
  }

  // Adiciona os parâmetros de consulta à URL
  const url = `${baseURL}/${window.currentProductId}/send-email?contactNote=${encodeURIComponent(clientEmail)}&quantityToDispatch=${quantityToDispatch}`;

  console.log('URL de envio:', url);

  console.log(valueToDispatch);

  const filename = window.currentPhoto;
  const productsVenderURL = `${clientURL}/${client.id}/productsVender/add/${window.currentProductId}/${quantityToDispatch}/${valueToDispatch}/${currentProduct.unitOfMeasure}/${currentProduct.name}`;
  const URL = filename && filename.trim() !== ""
    ? `${productsVenderURL}?filename=${encodeURIComponent(filename)}`
    : productsVenderURL;

  try {
    const response = await axios.post(url);
    console.log('E-mail enviado com sucesso:', response.data);
    await axios.post(URL);
    closeEmailModal();
  } catch (error) {
    // Exibe a mensagem de erro do backend no modal
    displayError(error.response.data || 'Erro desconhecido ao enviar e-mail.');
  }


}
function displayError(message) {
  const errorElement = document.getElementById('emailErrorMessage');
  errorElement.textContent = message;
  errorElement.style.display = 'block';
}

function closeEmailModal() {
  document.getElementById('emailModal').style.display = 'none';
  const errorElement = document.getElementById('emailErrorMessage');
  errorElement.style.display = 'none';
  errorElement.textContent = '';
}





function displayProductPhotos(photoUrls) {
  const carouselContainer = document.getElementById('product-carousel');
  const imagesHtml = photoUrls.map(url => `
    <div class="carousel-image">
      <img src="uploads/${url}" alt="Foto do Produto">
    </div>
  `).join('');
  carouselContainer.innerHTML = `
    <div class="carousel-images">
      ${imagesHtml}
    </div>
    <div class="carousel-controls">
      <span class="carousel-control" onclick="prevSlide()">&#10094;</span>
      <span class="carousel-control" onclick="nextSlide()">&#10095;</span>
    </div>
  `;

  let currentSlide = 0;
  const images = carouselContainer.querySelectorAll('.carousel-image');

  window.nextSlide = function () {
    currentSlide = (currentSlide + 1) % images.length;
    showSlide(currentSlide);
  }

  window.prevSlide = function () {
    currentSlide = (currentSlide - 1 + images.length) % images.length;
    showSlide(currentSlide);
  }

  function showSlide(index) {
    const carouselImages = carouselContainer.querySelector('.carousel-images');
    carouselImages.style.transform = `translateX(-${index * 100}%)`;
  }

  showSlide(currentSlide);
}

function displayProductHistory(history) {
  const historyContainer = document.getElementById('product-history');

  // Função para formatar cada linha com base na ação
  function formatHistoryEntry(entry) {
    let className;
    if (entry.includes('adicionado')) {
      className = 'added';
    } else if (entry.includes('removido')) {
      className = 'removed';
    } else {
      className = ''; // Caso padrão
    }
    return `<div class="history-entry ${className}"><p>${entry}</p></div>`;
  }

  // Exibindo o histórico formatado
  const formattedHistory = history.split('\n').map(formatHistoryEntry).join('');
  historyContainer.innerHTML = `
    <h3>Histórico do Produto</h3>
    ${formattedHistory}
  `;
}

async function increaseStock(productId, amount) {
  try {
    await axios.post(`${baseURL}/${productId}/increase?amount=${amount}`);
    location.reload();
  } catch (error) {
    console.error('Erro ao aumentar stock:', error);
  }
}

async function decreaseStock(productId, amount, soldToClientName) {
  try {


    const productResponse = await axios.get(`${baseURL}/${productId}`);

    const product = productResponse.data;
    // Chamada ao endpoint para diminuir o estoque
    await axios.post(`${baseURL}/${productId}/decrease?amount=${amount}&buyer=${encodeURIComponent(soldToClientName)}`);

    const clientsResponse = await axios.get(clientURL);
    const client = clientsResponse.data[0];

    // Chamada adicional para registrar o nome do cliente/vendedor
    if (soldToClientName) {
      const price = parseFloat(product.valuePerUnit) * parseFloat(amount);
      await axios.post(`${clientURL}/${client.id}/clientsSoldTo/add/${soldToClientName}/${price}`);
    }

    location.reload();
  } catch (error) {
    console.error('Erro ao diminuir stock:', error);
  }
}

function openModal(productId, action) {
  document.getElementById('modal').style.display = 'block';

  // Mostra ou esconde o botão de aumentar e diminuir stock
  document.getElementById('modal-increase-button').style.display = action === 'increase' ? 'inline-block' : 'none';
  document.getElementById('modal-decrease-button').style.display = action === 'decrease' ? 'inline-block' : 'none';

  // Mostra ou esconde o campo de nome do vendedor dependendo da ação
  document.getElementById('soldToClientName').style.display = action === 'decrease' ? 'inline-block' : 'none';

  window.currentSerialNumber = productId; // Salva o número de série atual para o modal
  window.currentAction = action; // Salva a ação atual (aumentar ou diminuir) para o modal
}

function closeModal() {
  // Esconder o modal
  document.getElementById('modal').style.display = 'none';

  // Limpar o campo de entrada do nome do vendedor
  const sellerNameInput = document.getElementById('soldToClientName');
  if (sellerNameInput) {
    sellerNameInput.value = ''; // Limpar o valor do campo
  }

  // Limpar os resultados da pesquisa
  const clientResults = document.getElementById('client-results');
  if (clientResults) {
    clientResults.innerHTML = ''; // Limpar o conteúdo da div
  }
}

async function submitStockChange(action) {
  const amount = document.getElementById('amount').value;
  const soldToClientName = document.getElementById('soldToClientName').value; // Captura o nome do vendedor

  if (!amount || amount <= 0) {
    console.log('Por favor, introduza um valor válido');
    return;
  }

  try {
    if (action === 'increase') {
      await increaseStock(window.currentSerialNumber, amount);
    } else {
      await decreaseStock(window.currentSerialNumber, amount, soldToClientName); // Passa o nome do vendedor apenas para "decrease"
    }
    closeModal();
  } catch (error) {
    console.error(`Erro ao ${action === 'increase' ? 'aumentar' : 'diminuir'} stock:`, error);
  }
}

const ADMIN_PASSWORD = 'admin123'; // Defina aqui a sua palavra-passe de administrador

function openAdminPasswordModal(productId) {
  document.getElementById('adminPasswordModal').style.display = 'block';
  document.getElementById('admin-error-message').textContent = ''; // Limpar mensagem de erro
  window.currentSerialNumber = productId; // Salvar o número de série atual para o modal da palavra-passe do administrador
}

function closeAdminPasswordModal() {
  document.getElementById('adminPasswordModal').style.display = 'none';
  document.getElementById('admin-error-message').textContent = ''; // Limpar mensagem de erro
}

function confirmDeleteProduct() {
  const enteredPassword = document.getElementById('adminPassword').value;
  const errorMessage = document.getElementById('admin-error-message');

  if (enteredPassword === ADMIN_PASSWORD) {
    deleteProduct(window.currentSerialNumber); // Prosseguir com a eliminação
    closeAdminPasswordModal();
  } else {
    errorMessage.textContent = 'Palavra-passe incorreta. Tente novamente.';
  }
}

async function deleteProduct(serialNumber) {
  try {
    await axios.delete(`${baseURL}/${serialNumber}`);
    window.location.href = 'products.html';
  } catch (error) {
    console.error('Erro ao eliminar produto:', error);
    document.getElementById('admin-error-message').textContent = 'Ocorreu um erro ao eliminar o produto. Por favor, tente novamente mais tarde.';
  }
}

function openMinimumQuantityModal(action) {
  document.getElementById('minimumQuantityModal').style.display = 'block';
  document.getElementById('minimum-increase-button').style.display = action === 'increase' ? 'block' : 'none';
  document.getElementById('minimum-decrease-button').style.display = action === 'decrease' ? 'block' : 'none';
}

function closeMinimumQuantityModal() {
  document.getElementById('minimumQuantityModal').style.display = 'none';
}

async function submitMinimumQuantityChange(action) {
  const urlParams = new URLSearchParams(window.location.search);
  const productId = urlParams.get('id');
  const amount = document.getElementById('minimumQuantityAmount').value;

  if (!amount || amount <= 0) {
    console.error('Por favor, introduza um valor válido');
    return;
  }

  try {
    const endpoint = action === 'increase' ? 'increase-minimum' : 'decrease-minimum';
    const response = await axios.post(`${baseURL}/${productId}/${endpoint}`, null, {
      params: { amount: parseInt(amount) }
    });

    if (response.status === 200) {
      console.log('Quantidade mínima atualizada com sucesso');
      closeMinimumQuantityModal();
      // Recarregar os detalhes do produto após a atualização
      window.location.reload();
    } else {
      console.error('Falha ao atualizar quantidade mínima');
    }
  } catch (error) {
    console.error('Erro ao atualizar quantidade mínima:', error);
  }
}

async function searchClients(prefix) {
  const clientResultsContainer = document.getElementById('client-results');

  if (!prefix) {
    clientResultsContainer.style.display = 'none';
    clientResultsContainer.innerHTML = '';
    return;
  }

  const clientsResponse = await axios.get(clientURL);
  const client = clientsResponse.data[0];

  try {
    // Alterado para a URL de pesquisa correta, assumindo que você tem esse endpoint configurado
    const response = await axios.get(`${clientURL}/${client.id}/clientsSoldTo/search`, {
      params: { prefix }
    });

    if (response.status === 200) {
      const clients = response.data;
      const resultsHtml = clients.map(client => `
        <div class="client-result" onclick="selectClient('${client}')">
          ${client}
        </div>
      `).join('');

      clientResultsContainer.innerHTML = resultsHtml;
      clientResultsContainer.style.display = 'block';
    } else {
      clientResultsContainer.innerHTML = '<p>Nenhum resultado encontrado</p>';
      clientResultsContainer.style.display = 'block';
    }
  } catch (error) {
    console.error('Erro ao pesquisar clientes:', error);
    clientResultsContainer.innerHTML = '<p>Erro ao obter resultados</p>';
    clientResultsContainer.style.display = 'block';
  }
}

function selectClient(clientName) {
  document.getElementById('soldToClientName').value = clientName;
  document.getElementById('client-results').style.display = 'none';
}

// Adiciona atalho de teclado
document.addEventListener('keydown', function (event) {
  if (event.ctrlKey && event.key === 'n') {
    event.preventDefault();
    window.location.href = 'addProduct.html';
  } else if (event.ctrlKey && event.key === 'p') {
    event.preventDefault();
    window.location.href = 'products.html';
  } else if (event.ctrlKey && event.key === 'c') {
    event.preventDefault();
    openPasswordModal();
  } else if (event.ctrlKey && event.key === 'i') {
    event.preventDefault();
    window.location.href = 'home.html';
  }
});
