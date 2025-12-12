package pe.edu.vallegrande.vinumaw.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import pe.edu.vallegrande.vinumaw.dto.SaleRequest;
import pe.edu.vallegrande.vinumaw.dto.SaleResponse;
import pe.edu.vallegrande.vinumaw.model.Sale;
import pe.edu.vallegrande.vinumaw.model.SaleDetail;
import pe.edu.vallegrande.vinumaw.repository.ClientRepository;
import pe.edu.vallegrande.vinumaw.repository.EmployeeRepository;
import pe.edu.vallegrande.vinumaw.repository.PaymentMethodRepository;
import pe.edu.vallegrande.vinumaw.repository.ProductRepository;
import pe.edu.vallegrande.vinumaw.repository.SaleRepository;
import pe.edu.vallegrande.vinumaw.repository.SaleDetailRepository;
import pe.edu.vallegrande.vinumaw.service.SaleService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SaleImpl implements SaleService {

    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final ProductRepository productRepository;
    private final SaleRepository saleRepository;
    private final SaleDetailRepository saleDetailRepository;

    public SaleImpl(
            ClientRepository clientRepository,
            EmployeeRepository employeeRepository,
            PaymentMethodRepository paymentMethodRepository,
        ProductRepository productRepository,
        SaleRepository saleRepository,
        SaleDetailRepository saleDetailRepository) {
        this.clientRepository = clientRepository;
        this.employeeRepository = employeeRepository;
        this.paymentMethodRepository = paymentMethodRepository;
        this.productRepository = productRepository;
        this.saleRepository = saleRepository;
        this.saleDetailRepository = saleDetailRepository;
    }

    @Transactional
    public SaleResponse save(SaleRequest request) {
        var client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        var employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));

        var payment = paymentMethodRepository.findById(request.getPaymentMethodId())
                .orElseThrow(() -> new RuntimeException("Método de Pago no encontrado"));

        // --- Crear la venta ---
        Sale sale = new Sale();
        sale.setClient(client);
        sale.setEmployee(employee);
        sale.setSaleDate(java.time.LocalDateTime.now());
        sale.setPaymentMethod(payment);
        sale.setStatus(true);

        // Guardar venta primero para tener su ID
        sale = saleRepository.save(sale);

        List<SaleDetail> details = new ArrayList<>();

        // --- Recorrer los productos del request ---
        for (SaleRequest.ProductRequest pr : request.getProducts()) {
            var product = productRepository.findById(pr.getProductId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

            if (product.getStock() < pr.getAmount()) {
                throw new RuntimeException("Stock insuficiente para: " + product.getName());
            }

            // Actualizar stock
            product.setStock(product.getStock() - pr.getAmount());
            productRepository.save(product);

            // --- Crear el detalle con su clave ---
            SaleDetail detail = new SaleDetail();

            detail.setSale(sale);
            detail.setProduct(product);
            detail.setAmount(pr.getAmount());
            detail.setUnitPrice(product.getUnitPrice());

            details.add(detail);
            saleDetailRepository.save(detail); // guarda el detalle
        }

        sale.setDetails(details);

        // Devuelve respuesta DTO
        return toDto(sale);
    }


    public static SaleResponse toDto(Sale sale) {
        SaleResponse dto = new SaleResponse();
        dto.setSaleId(sale.getId());
        dto.setSaleDate(sale.getSaleDate());
        dto.setStatus(sale.getStatus());

        // Cliente
        SaleResponse.ClientDto c = new SaleResponse.ClientDto();
        c.setClientId(sale.getClient().getId());
        c.setDocNum(sale.getClient().getDocType());
        c.setName(sale.getClient().getName());
        c.setSurnames(sale.getClient().getSurnames());
        dto.setClient(c);

        // Empleado
        SaleResponse.EmployeeDto e = new SaleResponse.EmployeeDto();
        e.setEmployeeId(sale.getEmployee().getId());
        e.setDocNum(sale.getEmployee().getDocType());
        e.setName(sale.getEmployee().getName());
        e.setSurnames(sale.getEmployee().getSurnames());
        dto.setEmployee(e);

        // Metodo de Pago
        SaleResponse.PaymentMethodDto pm = new SaleResponse.PaymentMethodDto();
        pm.setPaymentMethodId(sale.getPaymentMethod().getId());
        pm.setName(sale.getPaymentMethod().getName());
        pm.setDescription(sale.getPaymentMethod().getDescription());
        pm.setExtraCharges(sale.getPaymentMethod().getExtraCharges());
        dto.setPaymentMethod(pm);

        // Productos
        dto.setProducts(
            sale.getDetails().stream().map(d -> {
                SaleResponse.ProductDetailDto pd = new SaleResponse.ProductDetailDto();
                pd.setProductId(d.getProduct().getId());
                pd.setName(d.getProduct().getName());
                pd.setUnitPrice(d.getProduct().getUnitPrice());
                pd.setAmount(d.getAmount());
                pd.setSubtotal(d.getSubtotal());
                return pd;
            }).collect(Collectors.toList())
        );

        return dto;
    }

    public List<SaleResponse> findAll() {
        List<Sale> sales = saleRepository.findAll();

        return sales.stream().map(sale -> {
            SaleResponse response = new SaleResponse();
            response.setSaleId(sale.getId());
            response.setSaleDate(sale.getSaleDate());
            response.setStatus(sale.getStatus());

            // Mapear Cliente
            SaleResponse.ClientDto clientDto = new SaleResponse.ClientDto();
            clientDto.setClientId(sale.getClient().getId());
            clientDto.setDocNum(sale.getClient().getDocNum());
            clientDto.setName(sale.getClient().getName());
            clientDto.setSurnames(sale.getClient().getSurnames());
            response.setClient(clientDto);

            // Mapear Empleado
            SaleResponse.EmployeeDto employeeDto = new SaleResponse.EmployeeDto();
            employeeDto.setEmployeeId(sale.getEmployee().getId());
            employeeDto.setDocNum(sale.getEmployee().getDocNum());
            employeeDto.setName(sale.getEmployee().getName());
            employeeDto.setSurnames(sale.getEmployee().getSurnames());
            response.setEmployee(employeeDto);

            // Mapear Métodos de Pago
            SaleResponse.PaymentMethodDto paymentMethodDto = new SaleResponse.PaymentMethodDto();
            paymentMethodDto.setPaymentMethodId(sale.getPaymentMethod().getId());
            paymentMethodDto.setName(sale.getPaymentMethod().getName());
            paymentMethodDto.setDescription(sale.getPaymentMethod().getDescription());
            paymentMethodDto.setExtraCharges(sale.getPaymentMethod().getExtraCharges());
            response.setPaymentMethod(paymentMethodDto);

            // Mapear detalles de productos
            List<SaleDetail> details = saleDetailRepository.findBySale_Id(sale.getId());
            List<SaleResponse.ProductDetailDto> productDtos = details.stream().map(detail -> {
                SaleResponse.ProductDetailDto productDto = new SaleResponse.ProductDetailDto();
                productDto.setProductId(detail.getProduct().getId());
                productDto.setName(detail.getProduct().getName());
                productDto.setUnitPrice(detail.getProduct().getUnitPrice());
                productDto.setAmount(detail.getAmount());
                productDto.setSubtotal(detail.getSubtotal());
                return productDto;
            }).collect(Collectors.toList());
            response.setProducts(productDtos);

            return response;
        }).collect(Collectors.toList());
    }

}
