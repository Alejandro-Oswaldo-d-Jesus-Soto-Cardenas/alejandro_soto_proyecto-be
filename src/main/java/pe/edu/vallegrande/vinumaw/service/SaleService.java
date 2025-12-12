package pe.edu.vallegrande.vinumaw.service;

import java.util.List;

import pe.edu.vallegrande.vinumaw.dto.SaleRequest;
import pe.edu.vallegrande.vinumaw.dto.SaleResponse;

public interface SaleService {

    SaleResponse save(SaleRequest saleRequest);

    List<SaleResponse> findAll();

}
