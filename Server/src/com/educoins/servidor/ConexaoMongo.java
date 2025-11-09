package com.educoins.servidor;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoException;
import com.mongodb.ServerApi;
import com.mongodb.ServerApiVersion;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import io.github.cdimascio.dotenv.Dotenv;
import java.util.*;

public class ConexaoMongo {
       
     private static MongoClient mongoClient;
     private static MongoDatabase database;  
     
     public static MongoDatabase pegarBanco() {
            if (database == null) {
                   conectar();
            }
            return database;
     }
     
     private static void conectar() {
     
     	//Carrega as variáveis do arquivo .env
     	Dotenv dotenv = Dotenv.load();
     	String mongoUri = dotenv.get("MONGODB_URI");
     	String dbName = dotenv.get("DATABASE_NAME");
     
       	System.out.println("Conectando em: " + mongoUri);
        
        // Configura o server API
       	ServerApi serverApi = ServerApi.builder()
                .version(ServerApiVersion.V1)
                .build();
                
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString(mongoUri))
                .serverApi(serverApi)
                .build();
                
        try {
            // Create a new client and connect to the server
        	mongoClient = MongoClients.create(settings);
			database = mongoClient.getDatabase(dbName);

			database.runCommand(new Document("ping", 1));
			System.out.println("Conectado ao banco: " + dbName); 
        
        } catch (MongoException e) {
             System.err.println("Erro ao conectar." + e.getMessage());
        }
     }
     
     public static void fechar() {
          if (mongoClient != null) {
               mongoClient.close();
               mongoClient = null;
               database = null;
               System.out.println("Conexão encerrada.");
          }
     }
}

