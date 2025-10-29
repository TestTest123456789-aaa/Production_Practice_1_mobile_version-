package com.example.pp01_mobile;

import android.widget.Spinner;

public class Zayavka
{
    public String Id;
    public String Zakazchik;
    public Spinner Tip_Ekskursi;
    public String Kolvo_lydey;
    public String Contact_Phone;
    public String Data_Ispolnenia;
    public String Vremya_ekskursii;
    public String Contact_Email;

    public void setId(String id){this.Id = id;}
    public void setZakazchik(String zakazchik){this.Zakazchik = zakazchik;}
    public void setTip_Ekskursi(Spinner tip_Ekskursi){this.Tip_Ekskursi = tip_Ekskursi;}
    public void setKolvo_lydey(String kolvo_lydey){this.Kolvo_lydey = kolvo_lydey;}
    public void setContact_Phone(String contact_Phone){this.Contact_Phone = contact_Phone;}
    public void setData_Ispolnenia(String data_Ispolnenia){this.Data_Ispolnenia = data_Ispolnenia;}
    public void setVremya_ekskursii(String vremya_ekskursii){this.Vremya_ekskursii = vremya_ekskursii;}
    public void setContact_Email(String contact_Email){this.Contact_Email = contact_Email;}

    public String getId() {return  this.Id;}
    public String getZakazchik() {return  this.Zakazchik;}
    public Spinner getTip_Ekskursi() {return  this.Tip_Ekskursi;}
    public String getKolvo_lydey() {return  this.Kolvo_lydey;}
    public String getContact_Phone() {return  this.Contact_Phone;}
    public String getData_Ispolnenia() {return  this.Data_Ispolnenia;}
    public String getVremya_ekskursii() {return  this.Vremya_ekskursii;}
    public String getContact_Email() {return  this.Contact_Email;}
}
