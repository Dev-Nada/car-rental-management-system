package model;


public class User {
    private String username;
    private String password;
    private String role;

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public String getRole() {
        return role;
    }
    public void setRole(String role) {
        this.role = role;
    }
    
    public User( ){
        
    }


    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    

    public boolean checkPassword( String password){
return  this.password != null &&this.password.equals(password);
//.equals(): Strings بنستخدمها لمقارنة محتوى الـ 

    }

    
}

