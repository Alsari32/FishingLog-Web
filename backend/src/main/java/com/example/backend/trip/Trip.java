package com.example.backend.trip;

import com.example.backend.account.AppUser;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trips")
public class Trip
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AppUser owner;

    private String location;
    private LocalDate date;

    // Fish are saved and deleted together with their trip
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "trip_id", nullable = false)
    @OrderBy("id")
    private List<Fish> fish = new ArrayList<>();

    @Embedded
    private Spot spot;

    private String notes;

    // JPA needs an empty constructor to build a trip from a database row
    protected Trip() {}

    public Trip(AppUser owner, String location, LocalDate date, List<Fish> fish, Spot spot, String notes)
    {
        this.owner = owner;
        update(location, date, fish, spot, notes);
    }

    public void update(String location, LocalDate date, List<Fish> fish, Spot spot, String notes)
    {
        this.location = location;
        this.date = date;
        this.fish.clear();
        this.fish.addAll(fish);
        this.spot = spot;
        this.notes = notes;
    }

    public Long getId() { return id; }
    public String getLocation() { return location; }
    public LocalDate getDate() { return date; }
    public List<Fish> getFish() { return fish; }
    public Spot getSpot() { return spot; }
    public String getNotes() { return notes; }
}
