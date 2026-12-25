package com.emp;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class EmployeeDAO {
    private final JdbcTemplate jdbc;

    public EmployeeDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // id == null means Add, otherwise Update
    public void save(String id, String name, String email, String dept, String salary) {
        BigDecimal pay = new BigDecimal(salary);
        if (id == null || id.isEmpty()) {
            jdbc.update("INSERT INTO employee(name,email,department,salary) VALUES(?,?,?,?)",
                    name, email, dept, pay);
        } else {
            jdbc.update("UPDATE employee SET name=?,email=?,department=?,salary=? WHERE id=?",
                    name, email, dept, pay, Integer.parseInt(id));
        }
    }

    public List<String[]> findAll() {
        return jdbc.query("SELECT id,name,email,department,salary FROM employee ORDER BY id",
                (rs, i) -> new String[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5)});
    }

    public void delete(int id) {
        jdbc.update("DELETE FROM employee WHERE id=?", id);
    }
}
