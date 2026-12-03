package it.unisa.diem.softeng.group23.model;

public class Lecturer 
{
    private final String id;
    private String email;
    private String firstName;
    private String lastName;

    /**
     * @brief Costruttore per la creazione di un docente
     * 
     * @param id
     * @param email
     * @param firstName
     * @param lastName
     */
    public Lecturer(String id, String email, String firstName, String lastName) 
    {
        
    }


    public String getId() 
    {
        return id;
    }

    public String getEmail() 
    {
        return email;
    }

    public String getFirstName() 
    {
        return firstName;
    }
    
    public String getLastName()
    {
        return lastName;
    }


    
}
