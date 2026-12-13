package com.example.creditcard.api;

import com.example.creditcard.api.dto.*;
import com.example.creditcard.service.CardActivationService;
import com.example.creditcard.service.CreditApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApplicationController {
    private final CreditApplicationService applicationService;
    private final CardActivationService activationService;
    public ApplicationController(CreditApplicationService applicationService, CardActivationService activationService) {
        this.applicationService = applicationService; this.activationService = activationService;
    }

    @PostMapping("/applications")
    @Operation(summary = "Submit and automatically evaluate a credit card application")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Application processed"), @ApiResponse(responseCode = "400", description = "Request validation failed"), @ApiResponse(responseCode = "409", description = "Applicant already has an approved application")})
    public ResponseEntity<ApplicationResponse> submit(@Valid @RequestBody ApplicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(applicationService.submit(request));
    }

    @PostMapping("/cards/{cardId}/activate")
    @Operation(summary = "Activate a virtual card with a four digit PIN")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Card activated"), @ApiResponse(responseCode = "400", description = "PIN validation failed"), @ApiResponse(responseCode = "404", description = "Card not found"), @ApiResponse(responseCode = "409", description = "Card already active")})
    public MessageResponse activate(@PathVariable Long cardId, @Valid @RequestBody ActivateCardRequest request) {
        activationService.activate(cardId, request.pin());
        return new MessageResponse("Card activated successfully");
    }
}
