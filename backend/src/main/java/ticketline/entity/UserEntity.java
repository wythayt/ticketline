package ticketline.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;

//todo delete this temporary class

@Entity
public class UserEntity {
    @Id
    private Long id;

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
