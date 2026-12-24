package com.autoloc.controllers;

import com.autoloc.dao.impl.LocationDaoImpl;
import com.autoloc.dao.impl.VehiculeDaoImpl;
import com.autoloc.exceptions.BusinessException;
import com.autoloc.models.StatutVehicule;
import com.autoloc.models.Vehicule;
import com.autoloc.services.VehiculeService;
import com.autoloc.services.impl.VehiculeServiceImpl;
import com.autoloc.utils.AlertUtil;
import com.autoloc.utils.SceneManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

