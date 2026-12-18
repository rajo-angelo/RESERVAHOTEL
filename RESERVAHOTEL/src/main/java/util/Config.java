package util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Config {

    private static final Properties props = new Properties();

    static {
        try (InputStream in = Config.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new RuntimeException("Fichier db.properties introuvable dans les ressources.");
            }
            props.load(in);
        } catch (IOException e) {
            throw new RuntimeException("Impossible de lire db.properties", e);
        }
    }

    public static String get(String key) {
        String value = props.getProperty(key);
        if (value == null) {
            throw new RuntimeException("Clé manquante dans db.properties : " + key);
        }
        return value.trim();
    }
   
    public static String get(String cle, String defaut) {
    	
    	String valeur = System.getProperty(cle);
    	
    	if(valeur == null || valeur.isBlank()) {
    		valeur = System.getenv(cle);
    	}
    	
    	if( valeur == null || valeur.isBlank()) {
    		valeur = defaut;
    	}
    	
    	return valeur;
    }
}