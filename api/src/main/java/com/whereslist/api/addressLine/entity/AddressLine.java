package com.whereslist.api.addressLine.entity;

import com.whereslist.api.district.entity.District;
import com.whereslist.api.postalCode.entity.PostalCode;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * The line of an address, with the type, name and number.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "address_lines")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class AddressLine {

    /**
     * The unique identifier of the address line.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The name of the address, e.g., 4th, de mayo.
     */
    @Column(length = 60, nullable = false)
    @Length(min = 1, max = 60)
    @NotBlank(message = "The name of the address cannot be blank")
    private String name;

    /**
     * The district of the address.
     */
    @ManyToOne(cascade = CascadeType.PERSIST, optional = false)
    @NotNull(message = "The district cannot be null")
    @Valid
    private District district;

    /**
     * (Optional) The postal code.
     */
    @OneToOne(optional = true)
    @Valid
    private PostalCode postalCode;

    /**
     * Indicates whether the address line is revised or not. False by default.
     */
    @Column(columnDefinition = "boolean default false", nullable = false)
    private boolean isRevised;
}
