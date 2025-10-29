package com.example.pp01_mobile;

public class User
{
    public String Id;
    public String Login;
    public String Password;
    public void setId(String id){this.Id = id;}
    public void setLogin(String login){this.Login = login;}
    public void setPassword(String password){this.Password = password;}
    public String getId() {return  this.Id;}
    public String getLogin() {return  this.Login;}
    public String getPassword() {return  this.Password;}
}