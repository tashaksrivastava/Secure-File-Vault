package com.securefilevault.dao;
import com.securefilevault.model.User;
import com.securefilevault.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserDAO{
    public boolean saveUser(User user, String passwordHash)
            throws SQLException{
        
        String sql = "INSERT INTO users"
                + "(username, email, password_hash)"
                + "VALUES (?, ?, ?)";
                
        try( Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)){
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, passwordHash);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected == 1;
        }
    }   

    public Optional<User> findById(long userId)
            throws SQLException{

        String sql = "SELECT user_id, username, email, created_at"
                + " FROM users WHERE user_id = ?";

        try( Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)){
                ps.setLong(1, userId);
                try(ResultSet rs = ps.executeQuery()){
                    if(rs.next()){
                        return Optional.of(mapUser(rs));
                }
            return Optional.empty();
        }
    }     
}

public Optional<LoginData> findForLogin(String username)
        throws SQLException{
    
    String sql = "SELECT user_id, username, email,"
            + " password_hash, created_at"
            + " FROM users WHERE username = ?";

    try( Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)){ 

            ps.setString(1, username);
            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    User user = mapUser(rs);
                    String passwordHash = rs.getString("password_hash");

                    return Optional.of(new LoginData(user, passwordHash));
                }
                return Optional.empty();
            }
        }
    }     
private User mapUser(ResultSet rs)
            throws SQLException {

        User user = new User();

        user.setUserId(rs.getLong("user_id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));

        user.setCreatedAt(
            rs.getTimestamp("created_at").toLocalDateTime()
        );

        return user;
    }
public record LoginData(User user, String passwordHash){
    @Override
    public String toString(){
        return "LoginData[REDACTED]";
    }
    }
}    