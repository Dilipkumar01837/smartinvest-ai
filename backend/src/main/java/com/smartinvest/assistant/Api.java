package com.smartinvest.assistant;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class Api {
    private final Catalog catalog;
    private final AnalysisService analysis;
    public Api(Catalog catalog, AnalysisService analysis) { this.catalog=catalog; this.analysis=analysis; }
    public record Ask(@NotBlank @Size(max=1000) String question) {}
    public record Budget(@NotNull @Min(0) @Max(1000000000) Long amount) {}
    @GetMapping("/opportunities") public List<Opportunity> opportunities() { return catalog.all(); }
    @PostMapping("/budget") public List<AnalysisService.BudgetLine> budget(@Valid @RequestBody Budget request) { return analysis.budget(request.amount()); }
    @PostMapping("/ask") public AnalysisService.Answer ask(@Valid @RequestBody Ask request) { return analysis.ask(request.question()); }
}
