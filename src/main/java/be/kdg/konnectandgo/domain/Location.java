package be.kdg.konnectandgo.domain;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Embeddable
public class Location {
    private String address;
    private Double latitude;
    private Double longitude;
}

