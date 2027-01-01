package com.lotusteksolution.marshalling;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;
import jakarta.xml.bind.annotation.XmlType;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "person")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"name", "age", "joinedOn", "skills"})
public class Person {

    @XmlAttribute
    private long id;

    @XmlElement(required = true)
    private String name;

    private int age;

    @XmlElement(name = "joined-on")
    @XmlJavaTypeAdapter(LocalDateAdapter.class)
    private LocalDate joinedOn;

    @XmlElementWrapper(name = "skills")
    @XmlElement(name = "skill")
    private List<String> skills = new ArrayList<>();

    @XmlTransient
    private String internalToken;

    // Required by JAXB during unmarshalling
    public Person() {}

    public Person(long id, String name, int age, LocalDate joinedOn, List<String> skills, String internalToken) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.joinedOn = joinedOn;
        this.skills = skills == null ? new ArrayList<>() : new ArrayList<>(skills);
        this.internalToken = internalToken;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public LocalDate getJoinedOn() { return joinedOn; }
    public List<String> getSkills() { return skills; }
    public String getInternalToken() { return internalToken; }
}
