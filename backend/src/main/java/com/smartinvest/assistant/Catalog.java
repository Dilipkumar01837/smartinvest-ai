package com.smartinvest.assistant;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
@Repository
public class Catalog {
    private final JdbcTemplate jdbc;
    public Catalog(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public List<Opportunity> all() {
        return jdbc.query("SELECT * FROM opportunities ORDER BY id", (rs, n) ->
            new Opportunity(rs.getString("id"), rs.getString("name"), rs.getInt("unit_price"),
                rs.getInt("units_left"), rs.getInt("return_min"), rs.getInt("return_max"),
                rs.getString("risk"), rs.getInt("lock_months"), rs.getString("exit_terms")));
    }
}
