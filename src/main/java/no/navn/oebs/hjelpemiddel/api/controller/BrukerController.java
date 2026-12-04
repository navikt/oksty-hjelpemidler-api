package no.navn.oebs.hjelpemiddel.api.controller;

import lombok.AllArgsConstructor;
import no.nav.security.token.support.core.api.Protected;
import no.nav.security.token.support.core.api.Unprotected;
import no.navn.oebs.hjelpemiddel.api.service.BrukerService;
import org.openapitools.api.BrukerApi;
import org.openapitools.model.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.UUID;


@Controller
@AllArgsConstructor
public class BrukerController implements BrukerApi {

    private final BrukerService brukerService;

    @Unprotected
    @Override
    public ResponseEntity<Bruker> getBruker(UUID xCorrelationId, FnrRequestBody request) {
        Bruker bruker = brukerService.getBrukerByFnr(request.getFnr());
        return ResponseEntity.ok(bruker);
    }

    @Unprotected
    @Override
    public ResponseEntity<List<Brukerpass>> getBrukerPass(UUID xCorrelationId, FnrRequestBody request) {
        List<Brukerpass> brukerpass = brukerService.getBrukerpassByFnr(request.getFnr());
        return ResponseEntity.ok(brukerpass);
    }

    @Unprotected
    @Override
    public ResponseEntity<Adresser> getAdresser(UUID xCorrelationId, FnrRequestBody request){
        return ResponseEntity.ok(brukerService.getAdresserByFnr(request.getFnr()));
    }

    @Unprotected
    @Override
    public ResponseEntity<Adresse> getBostedsadresse(UUID xCorrelationId, FnrRequestBody request){
        return ResponseEntity.ok(brukerService.getBostedsadresseByFnr(request.getFnr()));
    }
}
