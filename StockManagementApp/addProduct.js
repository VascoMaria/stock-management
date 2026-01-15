document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('addProductForm');
    const submitButton = document.querySelector('button[type="submit"]');
    const dropZone = document.getElementById('dropZone');
    const fileInput = document.getElementById('photos');
    const filePreview = document.getElementById('filePreview');

    const dataTransfer = new DataTransfer();

    function addFiles(files) {
        const currentFiles = Array.from(dataTransfer.files);
        const newFiles = Array.from(files);

        const newFilesToAdd = newFiles.filter(file => 
            !currentFiles.some(existingFile => existingFile.name === file.name && existingFile.size === file.size)
        );

        newFilesToAdd.forEach(file => dataTransfer.items.add(file));

        updateFilePreview(dataTransfer.files);
    }

    function updateFilePreview(files) {
        filePreview.innerHTML = '';
        Array.from(files).forEach(file => {
            const filePreviewItem = document.createElement('div');
            filePreviewItem.className = 'file-preview-item';

            const fileIcon = document.createElement('img');
            fileIcon.src = 'https://img.icons8.com/material-outlined/24/000000/file.png';
            fileIcon.alt = 'File Icon';

            const fileName = document.createElement('p');
            fileName.textContent = file.name;

            const removeButton = document.createElement('button');
            removeButton.className = 'remove-btn';
            removeButton.textContent = '×';

            removeButton.addEventListener('click', () => {
                const filesArray = Array.from(dataTransfer.files);
                const updatedFiles = filesArray.filter(f => f.name !== file.name || f.size !== file.size);

                dataTransfer.items.clear();
                updatedFiles.forEach(f => dataTransfer.items.add(f));
                updateFilePreview(dataTransfer.files);
            });

            filePreviewItem.appendChild(fileIcon);
            filePreviewItem.appendChild(fileName);
            filePreviewItem.appendChild(removeButton);
            filePreview.appendChild(filePreviewItem);
        });
    }

    function showNotification(message, type) {
        const notification = document.createElement('div');
        notification.textContent = message;
        notification.className = `notification ${type}`;
        document.body.appendChild(notification);

        setTimeout(() => {
            notification.remove();
        }, 3000);
    }

    form.addEventListener('submit', async (e) => {
        e.preventDefault();

        submitButton.disabled = true;
        submitButton.textContent = 'Adicionando...';

        const formData = new FormData(form);

        const productData = {
            name: formData.get('name'),
            serialNumber: formData.get('serialNumber'),
            quantity: parseInt(formData.get('quantity'), 10),
            company: formData.get('company'),
            minimumQuantity: parseInt(formData.get('minimumQuantity'), 10),
            valuePerUnit: parseFloat(formData.get('valuePerUnit')),
            unitOfMeasure: formData.get('unitOfMeasure'), // Adicionando unidade de medida
            nickname: formData.get('nickname'), // Adicionando apelido
            photoUrls: []
        };

        try {
            const productResponse = await axios.post('http://localhost:8080/api/products', productData);
            const product = productResponse.data;

            const files = dataTransfer.files;
            for (let i = 0; i < files.length; i++) {
                const file = files[i];
                const photoFormData = new FormData();
                photoFormData.append('file', file);

                await axios.post(`http://localhost:8080/api/products/${product.id}/photos`, photoFormData, {
                    headers: {
                        'Content-Type': 'multipart/form-data'
                    }
                });
            }

            showNotification('Produto adicionado com sucesso!', 'success');

            form.reset();
            dataTransfer.items.clear();
            filePreview.innerHTML = '';

            setTimeout(() => {
                window.location.href = 'products.html';
            }, 1000);

        } catch (error) {
            console.error('Erro ao adicionar produto:', error.response ? error.response.data : error.message);
            showNotification('Failed to add product. Please try again.', 'error');
        } finally {
            submitButton.disabled = false;
            submitButton.textContent = 'Produto adicionado';
        }
    });

    dropZone.addEventListener('dragover', (e) => {
        e.preventDefault();
        dropZone.classList.add('dragover');
    });

    dropZone.addEventListener('dragleave', () => {
        dropZone.classList.remove('dragover');
    });

    dropZone.addEventListener('drop', (e) => {
        e.preventDefault();
        dropZone.classList.remove('dragover');
        const files = e.dataTransfer.files;
        addFiles(files);
    });

    fileInput.addEventListener('change', (e) => {
        const files = e.target.files;
        addFiles(files);
    });

    dropZone.addEventListener('click', () => {
        fileInput.click();
    });
});
