package tn.esprit.adouanileila4cce11.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.adouanileila4cce11.domain.Paiement;
import tn.esprit.adouanileila4cce11.services.IPaiementServices;

import java.util.List;

@RestController
@RequestMapping("/paiements")
@RequiredArgsConstructor
public class PaiementRestController {

    private final IPaiementServices paiementServices;

    @GetMapping
    public List<Paiement> findAll() {
        return paiementServices.findAll();
    }

    @GetMapping("/{id}")
    public Paiement findById(@PathVariable Long id) {
        return paiementServices.findById(id);
    }

    @PostMapping("/{id}/rembourser")
    public String rembourser(@PathVariable Long id) {
        return paiementServices.rembourser(id);
    }
}