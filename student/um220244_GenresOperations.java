package student;

import rs.ac.bg.etf.sab.operations.GenresOperations;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;



public class um220244_GenresOperations implements GenresOperations {

    private Connection connection;

    public um220244_GenresOperations(){
        connection = DB.getInstance().getConnection();
    }

    @Override
    public Integer addGenre(String s) {
        try (PreparedStatement check = connection.prepareStatement("Select 1 from zanr where Naziv = ?");
                PreparedStatement ps = connection.prepareStatement("Insert into Zanr VALUES (?)", Statement.RETURN_GENERATED_KEYS)){
            check.setString(1, s);
            ResultSet ch = check.executeQuery();
            while (ch.next()){
                return null;
            }
            ps.setString(1, s);
            ps.execute();
            ResultSet generatedKeys = ps.getGeneratedKeys();
            generatedKeys.next();
            return generatedKeys.getInt(1);

        } catch (Exception e){
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public Integer updateGenre(Integer integer, String s) {
        try(PreparedStatement ps = connection.prepareStatement("UPDATE Zanr SET Naziv = ? WHERE SifZ = ?",PreparedStatement.RETURN_GENERATED_KEYS)){
            ps.setString(1, s);
            ps.setInt(2, integer);
            ps.execute();
            int updateCount = ps.getUpdateCount();
            if (updateCount == 0){
                return null;
            }
            return integer;
        } catch (Exception e){
            //e.printStackTrace();
            return null;
        }

    }

    @Override
    public Integer removeGenre(Integer integer) {
        try(PreparedStatement ps = connection.prepareStatement("Delete from Zanr where SifZ = ?",PreparedStatement.RETURN_GENERATED_KEYS)){
            ps.setInt(1, integer);
            ps.execute();
            int updateCount = ps.getUpdateCount();
            if (updateCount == 0){
                return null;
            }
            return integer;
        } catch (Exception e){
            //e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean doesGenreExist(String s) {
        try (PreparedStatement check = connection.prepareStatement("Select 1 from zanr where Naziv = ?");
             ){
            check.setString(1, s);
            ResultSet ch = check.executeQuery();
            while (ch.next()){
                return true;
            }

        } catch (Exception e){
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public Integer getGenreId(String s) {
        try (PreparedStatement ps = connection.prepareStatement("select SifZ from Zanr where naziv = ?")){
            ps.setString(1, s);
            ResultSet rs = ps.executeQuery();
            while (rs.next()){
                return rs.getInt(1);
            }
            return null;
        } catch (Exception e){

        }
        return null;
    }

    @Override
    public List<Integer> getAllGenreIds() {
        try (PreparedStatement ps = connection.prepareStatement("select SifZ from Zanr")){
            ResultSet rs = ps.executeQuery();
            List<Integer> list = new ArrayList<>();
            while (rs.next()){
                list.add(rs.getInt(1));
            }
            return list;
        } catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }
}
