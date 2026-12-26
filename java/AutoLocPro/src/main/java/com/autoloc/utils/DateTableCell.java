package com.autoloc.utils;

import javafx.scene.control.TableCell;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

// On garde une LocalDate pour le tri et on change seulement son affichage.
public class DateTableCell<T> extends TableCell<T, LocalDate> {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    protected void updateItem(LocalDate date, boolean vide) {
        super.updateItem(date, vide);
        setText(vide || date == null ? null : date.format(FORMAT));
    }
}
