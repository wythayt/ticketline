package ticketline.domain.model;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;

//todo delete this temporary class

@Entity
public class User {
    @Id
    private Long id;

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
