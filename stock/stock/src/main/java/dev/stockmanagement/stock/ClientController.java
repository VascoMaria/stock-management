package dev.stockmanagement.stock;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    @Autowired
    private ClientService clientService;

    @PostMapping
    public ResponseEntity<Client> createClient(@RequestBody Client client) {
        return new ResponseEntity<>(clientService.createClient(client), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Client> getClientById(@PathVariable String id) {
        Optional<Client> client = clientService.getClientById(id);
        return client.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping
    public ResponseEntity<List<Client>> getAllClients() {
        return new ResponseEntity<>(clientService.getAllClients(), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClientById(@PathVariable String id) {
        try {
            clientService.deleteClientById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/{id}/budget/increment/{amount}")
    public ResponseEntity<Client> incrementBudget(@PathVariable String id, @PathVariable float amount) {
        try {
            Client updatedClient = clientService.incrementBudget(id, amount);
            return new ResponseEntity<>(updatedClient, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/{id}/budget/decrement/{amount}")
    public ResponseEntity<Client> decrementBudget(@PathVariable String id, @PathVariable float amount) {
        try {
            Client updatedClient = clientService.decrementBudget(id, amount);
            return new ResponseEntity<>(updatedClient, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/{id}/expenses/increment/{amount}")
    public ResponseEntity<Client> incrementExpenses(@PathVariable String id, @PathVariable float amount) {
        try {
            Client updatedClient = clientService.incrementExpenses(id, amount);
            return new ResponseEntity<>(updatedClient, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/{id}/expenses/decrement/{amount}")
    public ResponseEntity<Client> decrementExpenses(@PathVariable String id, @PathVariable float amount) {
        try {
            Client updatedClient = clientService.decrementExpenses(id, amount);
            return new ResponseEntity<>(updatedClient, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/{id}/earnings/increment/{amount}")
    public ResponseEntity<Client> incrementEarnings(@PathVariable String id, @PathVariable float amount) {
        try {
            Client updatedClient = clientService.incrementEarnings(id, amount);
            return new ResponseEntity<>(updatedClient, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/{id}/earnings/decrement/{amount}")
    public ResponseEntity<Client> decrementEarnings(@PathVariable String id, @PathVariable float amount) {
        try {
            Client updatedClient = clientService.decrementEarnings(id, amount);
            return new ResponseEntity<>(updatedClient, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/{id}/goal/increment/{amount}")
    public ResponseEntity<Client> incrementGoal(@PathVariable String id, @PathVariable float amount) {
        try {
            Client updatedClient = clientService.incrementGoal(id, amount);
            return new ResponseEntity<>(updatedClient, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/{id}/goal/decrement/{amount}")
    public ResponseEntity<Client> decrementGoal(@PathVariable String id, @PathVariable float amount) {
        try {
            Client updatedClient = clientService.decrementGoal(id, amount);
            return new ResponseEntity<>(updatedClient, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/{id}/clientsSoldTo/add/{soldToClientName}/{price}")
    public ResponseEntity<Client> addClientToSoldList(@PathVariable String id, @PathVariable String soldToClientName,
                                                      @PathVariable Float price) {
        try {
            Client updatedClient = clientService.addClientToSoldList(id, soldToClientName,price);
            return new ResponseEntity<>(updatedClient, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // Novo método para obter o top 3 clientes mais frequentes
    @GetMapping("/{id}/top3ClientsSoldTo")
    public ResponseEntity<List<ClientSaleInfo>> getTop3ClientsSoldTo(@PathVariable String id) {
        try {
            List<ClientSaleInfo> top3Clients = clientService.getTop3ClientsSoldTo(id);
            return new ResponseEntity<>(top3Clients, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/{id}/clientsSoldTo/search")
    public ResponseEntity<List<String>> searchClientsSoldToByPrefix(@PathVariable String id, @RequestParam String prefix) {
        try {
            List<String> matchingClients = clientService.searchClientsSoldToByPrefix(id, prefix);
            return new ResponseEntity<>(matchingClients, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping("/{id}/update-phone-or-nif")
    public ResponseEntity<Client> updatePhoneOrNif(@PathVariable String id,
                                                   @RequestParam(required = false) String phone,
                                                   @RequestParam(required = false) String nif) {
        try {
            Client updatedClient = clientService.updatePhoneOrNif(id, phone, nif);
            return new ResponseEntity<>(updatedClient, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping("/{id}/update-email")
    public ResponseEntity<Client> updateEmail(@PathVariable String id, @RequestParam String email) {
        try {
            Client updatedClient = clientService.updateEmail(id, email);
            return new ResponseEntity<>(updatedClient, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // Endpoint para adicionar um produto à lista productsVender do cliente
    @PostMapping("/{id}/productsVender/add/{productId}/{quantity}/{value}/{unitOfMeasure}/{name}")
    public ResponseEntity<Client> addProductToVenderList(
            @PathVariable String id,
            @PathVariable String productId,
            @PathVariable float quantity,
            @PathVariable float value,
            @PathVariable String unitOfMeasure,
            @PathVariable String name,
            @RequestParam(required = false) String filename) {
        try {
            // Chama o serviço passando todos os parâmetros necessários
            Client updatedClient = clientService.addProductToVenderList(id, productId, quantity, value, unitOfMeasure, filename,name);
            return new ResponseEntity<>(updatedClient, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }




    // Endpoint para remover um produto da lista productsVender do cliente
    @DeleteMapping("/{id}/productsVender/remove/{productId}")
    public ResponseEntity<Client> removeProductFromVenderList(@PathVariable String id, @PathVariable String productId) {
        try {
            Client updatedClient = clientService.removeProductFromVenderList(id, productId);
            return new ResponseEntity<>(updatedClient, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/{id}/productsVender")
    public ResponseEntity<List<ProductInfo>> getProductsVenderByClientId(@PathVariable String id) {
        try {
            // Chama o serviço para obter a lista de ProductInfo
            List<ProductInfo> productsVender = clientService.getProductsVenderByClientId(id);
            return new ResponseEntity<>(productsVender, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }




}
