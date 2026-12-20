package com.autoloc.services;

import com.autoloc.models.Client;

import java.util.List;

public interface ClientService {

    List<Client> listerTous();

    List<Client> rechercher(String motCle);

    Client ajouterClient(Client client);

    Client modifierClient(Client client);

    void supprimerClient(Long id);
}
