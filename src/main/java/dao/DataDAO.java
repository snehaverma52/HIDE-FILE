package dao;
import db.MyConnection;
import model.Data;

import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DataDAO {
    public static List<Data> getAllFiles(String email) throws SQLException {
        Connection connection = MyConnection.getConnection();
        PreparedStatement ps = connection.prepareStatement("SELECT * from data where email = ?");
        ps.setString(1, email);
        ResultSet rs = ps.executeQuery();
        List<Data> files = new ArrayList<>();
        while (rs.next()) {
            int id = rs.getInt(1);
            String name = rs.getString(2);
            String path = rs.getString(3);
            String binData = rs.getString(4);
            files.add(new Data(id, name, path,binData));
        }
        return files;
    }

    public static int hideFile(Data file) throws SQLException, IOException {
        Connection connection = MyConnection.getConnection();

        // Step 1: File existance check
        File f = new File(file.getPath());
        if (!f.exists()) {
            // Agar file nahi milti to ek custom exception throw kar sakte hain
            // ya bas ek informative message print kar sakte hain
            System.out.println("Error: The specified file does not exist at " + file.getPath());
            return 0; // Operation failed
        }

        PreparedStatement ps = connection.prepareStatement(
                "INSERT into data (name,path,email,bin_data) VALUES (?,?,?,?)");
        ps.setString(1, file.getFileName());
        ps.setString(2, file.getPath());
        ps.setString(3, file.getEmail());

        // FileReader ko sirf tabhi create karein jab file exist karti ho
        FileReader fr = new FileReader(f);
        ps.setCharacterStream(4, fr, f.length());
        int ans = ps.executeUpdate();
        fr.close();
        f.delete();
        return ans;
    }


    public static void unhide(int id) throws SQLException ,IOException{
        Connection connection= MyConnection.getConnection();

        // Sahi SELECT statement aur executeQuery() ka use
        PreparedStatement selectPs = connection.prepareStatement("SELECT path, bin_data FROM data WHERE id=?");
        selectPs.setInt(1, id);
        ResultSet rs = selectPs.executeQuery();

        if(rs.next()){ // Check karein ki result mein koi row hai ya nahi
            String path= rs.getString("path");
            Clob c = rs.getClob("bin_data");

            Reader r = c.getCharacterStream();
            FileWriter fw = new FileWriter(path);
            int i;
            while(( i = r.read()) != -1){
                fw.write((char) i);
            }
            fw.close();

            // Delete statement alag se
            PreparedStatement deletePs = connection.prepareStatement("DELETE FROM data WHERE id = ?");
            deletePs.setInt(1, id);
            deletePs.executeUpdate();

            System.out.println("Successfully unhidden");
        } else {
            System.out.println("File with the given ID was not found.");
        }
    }

}
