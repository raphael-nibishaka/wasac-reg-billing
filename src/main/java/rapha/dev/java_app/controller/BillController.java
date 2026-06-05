package rapha.dev.java_app.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import rapha.dev.java_app.domain.enums.BillStatus;
import rapha.dev.java_app.dto.request.GenerateBillRequest;
import rapha.dev.java_app.dto.response.MessageResponse;
import rapha.dev.java_app.dto.response.BillResponse;
import rapha.dev.java_app.service.BillService;

import java.util.List;

// Bill lifecycle: generate (PENDING) → approve (APPROVED) → pay (PAID via DB trigger) or mark-overdue (penalty).
@RestController
@RequestMapping("/api/bills")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Bill Management")
@PreAuthorize("isAuthenticated()")
public class BillController {

    private final BillService billService;

    // Builds bill from an unbilled meter reading using the active tariff for that meter type.
    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    @Operation(summary = "Generate bill from reading")
    public BillResponse generateBill(@Valid @RequestBody GenerateBillRequest request) {
        return billService.generateBill(request);
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    @Operation(summary = "Approve bill")
    public BillResponse approveBill(@PathVariable Long id) {
        return billService.approveBill(id);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    @Operation(summary = "List all bills")
    public List<BillResponse> getAllBills() {
        return billService.getAllBills();
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    @Operation(summary = "List bills by status")
    public List<BillResponse> getBillsByStatus(@PathVariable BillStatus status) {
        return billService.getBillsByStatus(status);
    }

    @GetMapping("/overdue")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    @Operation(summary = "List overdue bills")
    public List<BillResponse> getOverdueBills() {
        return billService.getOverdueBills();
    }

    // Batch job: sets APPROVED past-due bills to OVERDUE and applies tariff penalty percentage.
    @PostMapping("/mark-overdue")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    @Operation(summary = "Mark overdue bills and apply penalties")
    public MessageResponse markOverdueBills() {
        int updated = billService.markOverdueBills();
        return new MessageResponse(updated + " bill(s) marked as overdue");
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    @Operation(summary = "Cancel pending bill")
    public void cancelBill(@PathVariable Long id) {
        billService.cancelBill(id);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE', 'CUSTOMER')")
    @Operation(summary = "Get bill by ID")
    public BillResponse getBillById(@PathVariable Long id) {
        return billService.getBillById(id);
    }

    @GetMapping("/reference/{reference}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE', 'CUSTOMER')")
    @Operation(summary = "Get bill by reference")
    public BillResponse getBillByReference(@PathVariable String reference) {
        return billService.getBillByReference(reference);
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE', 'CUSTOMER')")
    @Operation(summary = "Get bills by customer")
    public List<BillResponse> getBillsByCustomer(@PathVariable Long customerId) {
        return billService.getBillsByCustomer(customerId);
    }
}
