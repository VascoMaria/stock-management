package dev.stockmanagement.stock;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ClientService {

    @Autowired
    private ClientRepository clientRepository;

    public Client createClient(Client client) {
        return clientRepository.save(client);
    }

    public Optional<Client> getClientById(String id) {
        return clientRepository.findById(new ObjectId(id));
    }

    public Client updateClient(Client client) {
        return clientRepository.save(client);
    }

    public void deleteClientById(String id) {
        clientRepository.deleteById(new ObjectId(id));
    }

    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }


    public Client addProductToVenderList(String clientId, String productId, float quantity, float value, String unitOfMeasure, String filename,String name) {
        // Busca o cliente pelo ID, lança exceção se não encontrado
        Client client = getClientById(clientId).orElseThrow(() -> new RuntimeException("Client not found"));

        // Verifica se o produto já está na lista para evitar duplicados
        boolean productExists = client.getProductsVender().stream()
                .anyMatch(p -> p.getProductId().equals(productId));

        if (!productExists) {
            // Cria um novo objeto ProductInfo com os parâmetros fornecidos
            ProductInfo productInfo = new ProductInfo(productId, quantity, value, unitOfMeasure, filename,name);

            // Adiciona o novo ProductInfo à lista de produtos a serem vendidos
            client.getProductsVender().add(productInfo);
        }

        // Salva o cliente com a nova lista de produtos
        return clientRepository.save(client);
    }




    public Client removeProductFromVenderList(String clientId, String productId) {
        // Busca o cliente pelo ID, lança exceção se não encontrado
        Client client = getClientById(clientId).orElseThrow(() -> new RuntimeException("Client not found"));

        // Remove o ProductInfo da lista se o productId existir
        client.getProductsVender().removeIf(productInfo -> productInfo.getProductId().equals(productId));

        // Salva o cliente com a lista atualizada
        return clientRepository.save(client);
    }


    public List<ProductInfo> getProductsVenderByClientId(String clientId) {
        // Busca o cliente pelo ID, lança exceção se não encontrado
        Client client = getClientById(clientId).orElseThrow(() -> new RuntimeException("Client not found"));

        // Retorna a lista de ProductInfo (productsVender)
        return client.getProductsVender();
    }



    public Client incrementBudget(String id, float amount) {
        Client client = getClientById(id).orElseThrow(() -> new RuntimeException("Client not found"));
        client.setBudget(client.getBudget() + amount);
        return clientRepository.save(client);
    }

    public Client decrementBudget(String id, float amount) {
        Client client = getClientById(id).orElseThrow(() -> new RuntimeException("Client not found"));
        client.setBudget(client.getBudget() - amount);
        return clientRepository.save(client);
    }

    public Client incrementExpenses(String id, float amount) {
        Client client = getClientById(id).orElseThrow(() -> new RuntimeException("Client not found"));
        client.setExpenses(client.getExpenses() + amount);
        return clientRepository.save(client);
    }

    public Client decrementExpenses(String id, float amount) {
        Client client = getClientById(id).orElseThrow(() -> new RuntimeException("Client not found"));
        client.setExpenses(client.getExpenses() - amount);
        return clientRepository.save(client);
    }

    public Client incrementEarnings(String id, float amount) {
        Client client = getClientById(id).orElseThrow(() -> new RuntimeException("Client not found"));
        client.setEarnings(client.getEarnings() + amount);
        return clientRepository.save(client);
    }

    public Client decrementEarnings(String id, float amount) {
        Client client = getClientById(id).orElseThrow(() -> new RuntimeException("Client not found"));
        client.setEarnings(client.getEarnings() - amount);
        return clientRepository.save(client);
    }

    public Client incrementGoal(String id, float amount) {
        Client client = getClientById(id).orElseThrow(() -> new RuntimeException("Client not found"));
        client.setGoal(client.getGoal() + amount);
        return clientRepository.save(client);
    }

    public Client decrementGoal(String id, float amount) {
        Client client = getClientById(id).orElseThrow(() -> new RuntimeException("Client not found"));
        client.setGoal(client.getGoal() - amount);
        return clientRepository.save(client);
    }

    // Novo método para adicionar cliente ao clientsSoldTo
    public Client addClientToSoldList(String clientId, String soldToClientName, float price) {
        Client client = getClientById(clientId).orElseThrow(() -> new RuntimeException("Client not found"));

        // Normalizar o nome para letras minúsculas
        String formattedName = capitalizeFirstLetter(soldToClientName);

        // Normalizar para letras minúsculas para comparação no mapa
        String normalizedClientName = soldToClientName.toLowerCase();

        // Mapa de clientes vendidos
        Map<String, Float> clientsSoldTo = client.getClientsSoldTo();

        // Buscar a chave existente no mapa que corresponda ao nome normalizado
        String existingKey = clientsSoldTo.keySet()
                .stream()
                .filter(key -> key.equalsIgnoreCase(normalizedClientName
                ))
                .findFirst()
                .orElse(null);

        if (existingKey != null) {
            // Se já existe, incrementar o contador da chave existente
            clientsSoldTo.put(existingKey, clientsSoldTo.get(existingKey) + price);
        } else {
            // Se não existe, adicionar com a capitalização correta
            clientsSoldTo.put(formattedName, price);
        }

        // Atualizar o cliente e salvar
        client.setClientsSoldTo(clientsSoldTo);
        return clientRepository.save(client);
    }


    // Método auxiliar para capitalizar a primeira letra
    private String capitalizeFirstLetter(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
    }

    public List<ClientSaleInfo> getTop3ClientsSoldTo(String clientId) {
        // Obtém o cliente pelo ID fornecido e lança uma exceção se não for encontrado
        Client client = getClientById(clientId).orElseThrow(() -> new RuntimeException("Client not found"));

        // Obtém o mapa de clientes vendidos e ordena por valor decrescente
        return client.getClientsSoldTo()
                .entrySet()
                .stream()
                .filter(entry -> !entry.getValue().isNaN() && entry.getValue() != null) // Filtra valores NaN e nulos
                .sorted(Map.Entry.<String, Float>comparingByValue(Comparator.reverseOrder())) // Ordena em ordem decrescente
                .limit(3) // Limita aos 3 primeiros
                .map(entry -> new ClientSaleInfo(entry.getKey(), entry.getValue())) // Mapeia para ClientSaleInfo
                .collect(Collectors.toList()); // Coleta o resultado em uma lista
    }


    // Novo método para buscar clientes vendidos pelo prefixo
    public List<String> searchClientsSoldToByPrefix(String clientId, String prefix) {
        Client client = getClientById(clientId).orElseThrow(() -> new RuntimeException("Client not found"));

        // Normalizar o prefixo para evitar problemas de case sensitivity
        String normalizedPrefix = prefix.toLowerCase();

        // Filtrar os nomes que começam com o prefixo fornecido
        return client.getClientsSoldTo().keySet().stream()
                .filter(name -> name.toLowerCase().startsWith(normalizedPrefix))
                .sorted() // Ordena alfabeticamente os resultados
                .collect(Collectors.toList());
    }

    // Método para alterar o número de telefone ou NIF de um cliente
    public Client updatePhoneOrNif(String clientId, String newPhone, String newNif) {
        Client client = getClientById(clientId).orElseThrow(() -> new RuntimeException("Client not found"));

            if (newPhone != null && !newPhone.isEmpty()) {
                client.setNumberPhone(newPhone);
            }

            if (newNif != null && !newNif.isEmpty()) {
                client.setNif(newNif);
            }

            return clientRepository.save(client);

    }

    // Método para alterar o email de um cliente
    public Client updateEmail(String clientId, String newEmail) {
        Client client = getClientById(clientId).orElseThrow(() -> new RuntimeException("Client not found"));
            client.setEmail(newEmail);
            return clientRepository.save(client);
    }
}
