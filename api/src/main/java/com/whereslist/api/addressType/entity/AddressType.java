package com.whereslist.api.addressType.entity;

import com.whereslist.api.text.entity.Text;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * The type of an address, e.g., street, avenue.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "address_types")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class AddressType {

    /**
     * The unique identifier of the address type.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The type of the address, e.g., street, avenue.
     */
    @Column(length = 20, nullable = false)
    @Length(min = 1, max = 20)
    @NotBlank(message = "The type of the address cannot be empty")
    @Getter(AccessLevel.NONE)
    private String name;

    @OneToOne(cascade = CascadeType.PERSIST)
    private Text text;

    public String getName() {
        return this.text.getTextTranslated(name);
    }

}
