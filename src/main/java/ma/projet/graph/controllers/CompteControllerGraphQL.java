package ma.projet.graph.controllers;

import lombok.AllArgsConstructor;
import ma.projet.graph.entities.*;
import ma.projet.graph.graphql.CompteInput;
import ma.projet.graph.graphql.TransactionInput;
import ma.projet.graph.repositories.CompteRepository;
import ma.projet.graph.repositories.TransactionRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@AllArgsConstructor
public class CompteControllerGraphQL {

    private final CompteRepository compteRepository;
    private final TransactionRepository transactionRepository;

    @QueryMapping public List<Compte> allComptes() { return compteRepository.findAll(); }
    @QueryMapping public Compte compteById(@Argument Long id) { return compteRepository.findById(id).orElse(null); }

    @QueryMapping
    public Map<String, Object> totalSolde() {
        long count = compteRepository.count();
        Double sum = compteRepository.sumSoldes();
        if (sum == null) sum = 0.0;
        double average = count > 0 ? sum / count : 0.0;

        Map<String, Object> result = new HashMap<>();
        result.put("count", (int) count);
        result.put("sum", sum.floatValue());
        result.put("average", (float) average);
        return result;
    }

    @QueryMapping public List<Transaction> compteTransactions(@Argument Long id) { return transactionRepository.findByCompteId(id); }
    @QueryMapping public List<Transaction> allTransactions() { return transactionRepository.findAll(); }

    @QueryMapping
    public Map<String, Object> transactionStats() {
        long count = transactionRepository.count();
        Double depots = transactionRepository.sumByType(TypeTransaction.DEPOT);
        Double retraits = transactionRepository.sumByType(TypeTransaction.RETRAIT);
        if (depots == null) depots = 0.0;
        if (retraits == null) retraits = 0.0;

        Map<String, Object> result = new HashMap<>();
        result.put("count", (int) count);
        result.put("sumDepots", depots.floatValue());
        result.put("sumRetraits", retraits.floatValue());
        return result;
    }

    @MutationMapping
    public Compte saveCompte(@Argument CompteInput input) throws Exception {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Compte c = new Compte();
        c.setSolde(input.getSolde());
        c.setDateCreation(sdf.parse(input.getDateCreation()));
        c.setType(input.getType());
        return compteRepository.save(c);
    }

    @MutationMapping
    public Transaction addTransaction(@Argument TransactionInput input) throws Exception {
        Compte compte = compteRepository.findById(input.getCompteId())
                .orElseThrow(() -> new RuntimeException("Compte non trouvé"));

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Transaction t = new Transaction();
        t.setMontant(input.getMontant());
        t.setDate(sdf.parse(input.getDate()));
        t.setType(input.getType());
        t.setCompte(compte);

        if (input.getType() == TypeTransaction.DEPOT) {
            compte.setSolde(compte.getSolde() + input.getMontant());
        } else {
            compte.setSolde(compte.getSolde() - input.getMontant());
        }

        compteRepository.save(compte);
        return transactionRepository.save(t);
    }
}