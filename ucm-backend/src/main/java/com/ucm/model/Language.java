package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "languages")
public class Language {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(name = "native_name", nullable = false)
    private String nativeName;

    private String script;

    private Integer rtl = 0;

    private Integer active = 1;

    public Language() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String c) { this.code = c; }
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
    public String getNativeName() { return nativeName; }
    public void setNativeName(String n) { this.nativeName = n; }
    public String getScript() { return script; }
    public void setScript(String s) { this.script = s; }
    public Integer getRtl() { return rtl; }
    public void setRtl(Integer r) { this.rtl = r; }
    public Integer getActive() { return active; }
    public void setActive(Integer a) { this.active = a; }
}
