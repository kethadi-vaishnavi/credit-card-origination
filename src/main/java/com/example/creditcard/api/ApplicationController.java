package com.example.creditcard.api;

import com.example.creditcard.api.dto.*;
import com.example.creditcard.service.CreditApplicationService;
import com.example.creditcard.service.PinChangeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "${app.cors.allowed-origin:http://localhost:5173}")
@RequestMapping("/api")
public class ApplicationController {
    private final CreditApplicationService applicationService;
    private final PinChangeService pinChangeService;
    public ApplicationController(CreditApplicationService applicationService, PinChangeService pinChangeService) {
        this.applicationService = applicationService; this.pinChangeService = pinChangeService;
    }
    @PostMapping("/applications")
    @Operation(summary = "Apply for a credit card and calculate a credit score")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Application processed"), @ApiResponse(responseCode = "400", description = "Validation failed")})
    public ResponseEntity<ApplicationResponse> submit(@Valid @RequestBody ApplicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(applicationService.submit(request));
    }
    @PostMapping("/cards/pin/change")
    @Operation(summary = "Complete first time setup by changing the initial card PIN")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "PIN changed and audited"), @ApiResponse(responseCode = "400", description = "Validation failed"), @ApiResponse(responseCode = "401", description = "Initial PIN or identity document did not match"), @ApiResponse(responseCode = "404", description = "Card not found"), @ApiResponse(responseCode = "409", description = "PIN setup already completed")})
    public MessageResponse changePin(@Valid @RequestBody ChangePinRequest request) {
        pinChangeService.change(request);
        return new MessageResponse("PIN changed successfully");
    }
}
