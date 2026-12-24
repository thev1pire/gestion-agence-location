package com.autoloc.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 *  Entité métier représentant la table `client`.
 */

@Data

@NoArgsConstructor
@AllArgsConstructor
public class Client {

    private Long id;
    private String cin;
    private String nom;
    private String prenom;
    private String telephone;
    private String email;
    private String numeroPermis;
    private LocalDate dateInscription;


}
