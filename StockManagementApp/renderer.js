const baseURL = 'http://localhost:8080/api/products';

document.addEventListener('DOMContentLoaded', () => {
  let allProducts = [];

  async function fetchProducts() {
    try {
      const response = await axios.get(baseURL);
      allProducts = response.data; // Armazena todos os produtos
      displayProducts(allProducts);
    } catch (error) {
      console.error('Erro ao buscar produtos:', error);
    }
  }

  function displayProducts(products) {
    const productsContainer = document.getElementById('products');
    productsContainer.innerHTML = '';
  
    if (products.length === 0) {
      const noProductsMessage = document.createElement('p');
      noProductsMessage.textContent = 'Nenhum produto encontrado.';
      productsContainer.appendChild(noProductsMessage);
      return;
    }
  
    products.forEach(product => {
      const minStock = product.minimumQuantity;
      const progressPercentage = (product.quantity / minStock) * 100;
      let progressBarClass;
  
      if (product.quantity <= minStock) {
        progressBarClass = 'red';
      } else if (product.quantity > minStock && product.quantity <= minStock + 10) {
        progressBarClass = 'yellow';
      } else {
        progressBarClass = 'green';
      }
  
      const productDiv = document.createElement('div');
      productDiv.classList.add('product');
      productDiv.innerHTML = `
        <a href="product-details.html?id=${product.id}" style="text-decoration: none; color: inherit;">
          ${product.photoUrls && product.photoUrls.length > 0 ? `
            <img src="uploads/${product.photoUrls[0]}" alt="${product.name}" class="product-photo">
          ` : '<p>Sem foto disponível</p>'}
          <h2>${product.name}</h2>
          <p class="nickname">${product.nickname || ''}</p> <!-- Exibindo o nickname sem "Nickname:" -->
          <p class="company">${product.company || ''}</p> <!-- Exibindo a empresa do produto -->
          <p>Número de Série: ${product.serialNumber}</p>
          <p>Quantidade: ${product.quantity}</p>
        </a>
        <div class="progress-container">
          <div class="progress-bar ${progressBarClass}" style="width: ${progressPercentage}%;"></div>
        </div>
      `;
  
      productDiv.dataset.progressBarClass = progressBarClass; // Armazena a cor para o filtro
      productsContainer.appendChild(productDiv);
    });
  }

  async function increaseStock(serialNumber) {
    try {
      await axios.post(`${baseURL}/${serialNumber}/increase`, { amount: 10 });
      fetchProducts();
    } catch (error) {
      console.error('Erro ao aumentar estoque:', error);
    }
  }

  async function decreaseStock(serialNumber) {
    try {
      await axios.post(`${baseURL}/${serialNumber}/decrease`, { amount: 10 });
      fetchProducts();
    } catch (error) {
      console.error('Erro ao diminuir estoque:', error);
    }
  }

  async function deleteProduct(serialNumber) {
    try {
      await axios.delete(`${baseURL}/${serialNumber}`);
      fetchProducts();
    } catch (error) {
      console.error('Erro ao deletar produto:', error);
    }
  }

  async function searchProducts() {
    const searchValue = document.getElementById('searchInput').value.trim();
    const searchType = document.querySelector('input[name="searchType"]:checked').value;

    if (!searchValue) {
      displayProducts(allProducts); // Mostra todos os produtos se a busca estiver vazia
      return;
    }

    try {
      let response;
      if (searchType === 'name') {
        response = await axios.get(`${baseURL}/search?name=${searchValue}`);
      } else if (searchType === 'serialNumber') {
        response = await axios.get(`${baseURL}/search?serialNumber=${searchValue}`);
      }

      if (response.status === 200) {
        const data = response.data;
        if (Array.isArray(data) && data.length > 0) {
          displayProducts(data);
        } else if (!Array.isArray(data) && data) {
          displayProducts([data]);
        } else {
          displayProducts([]);
        }
      } else {
        displayProducts([]);
      }
    } catch (error) {
      console.error('Erro ao buscar produtos:', error);
      displayProducts([]);
    }
  }

  // Função para filtrar produtos por cor
  function filterProductsByColor(color) {
    const filteredProducts = color === 'all'
      ? allProducts
      : allProducts.filter(product => {
          const minStock = product.minimumQuantity;
          const progressPercentage = (product.quantity / minStock) * 100;
          if (color === 'red') return product.quantity <= minStock;
          if (color === 'yellow') return product.quantity > minStock && product.quantity <= minStock + 10;
          if (color === 'green') return product.quantity > minStock + 10;
        });
    displayProducts(filteredProducts);
  }

  // Adiciona atalho de teclado
  document.addEventListener('keydown', function(event) {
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

  document.getElementById('searchInput').addEventListener('input', searchProducts);

  fetchProducts();

  window.searchProducts = searchProducts;
  window.increaseStock = increaseStock;
  window.decreaseStock = decreaseStock;
  window.deleteProduct = deleteProduct;
  window.filterProductsByColor = filterProductsByColor; // Expondo a função para uso no HTML
});
