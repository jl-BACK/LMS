package edu.unimag.Lms.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "instructor_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class InstructorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne
    @JoinColumn(name = "instructor_id", referencedColumnName = "id",unique = true)
    private Instructor instructor;

    @Column(nullable = false)
    private String phone;

    @Column(nullable = false)
    private String bio;


}
