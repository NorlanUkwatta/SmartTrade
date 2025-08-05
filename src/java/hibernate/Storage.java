package hibernate;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "storage")
public class Storage implements Serializable{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)        
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "value",length = 20,nullable = false)
    private String value;

    public Storage(){
        
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
