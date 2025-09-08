package com.allocate.taskdispatcher.model;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Engineer {

    @Id
    private String id;

    private String name;

    private boolean available;

    private String location;

    @ElementCollection
    private List<String> skillset;
}



