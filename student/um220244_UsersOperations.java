package student;

import rs.ac.bg.etf.sab.operations.UsersOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class um220244_UsersOperations implements UsersOperations {

    Connection connection;

    public um220244_UsersOperations(){
        connection = DB.getInstance().getConnection();
    }


    @Override
    public Integer addUser(String s) {
        try (PreparedStatement ps = connection.prepareStatement("insert into korisnik(KorIme) values (?)", PreparedStatement.RETURN_GENERATED_KEYS)){
            ps.setString(1, s);
            ps.execute();
            ResultSet rs = ps.getGeneratedKeys();
            rs.next();
            return rs.getInt(1);
        } catch (Exception e){
           // e.printStackTrace();
        }
        return null;
    }

    @Override
    public Integer updateUser(Integer integer, String s) {
        try (PreparedStatement ps = connection.prepareStatement("update korisnik set korime = ? where sifk = ?")){
            ps.setString(1, s);
            ps.setInt(2, integer);
            ps.execute();
            if(ps.getUpdateCount() == 0){
                return null;
            }
            return integer;
        } catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Integer removeUser(Integer integer) {
        try (PreparedStatement ps = connection.prepareStatement("delete from korisnik where sifk = ?")){
            ps.setInt(1, integer);
            ps.execute();
            if(ps.getUpdateCount() == 0){
                return null;
            }
            return integer;
        } catch (Exception e){

        }
        return null;
    }

    @Override
    public boolean doesUserExist(String s) {
        try (PreparedStatement ps = connection.prepareStatement("select 1 from korisnik where korime = ?")){
            ps.setString(1, s);
            if(ps.executeQuery().next()){
                return true;
            }
            return false;
        } catch (Exception e){
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public Integer getUserId(String s) {
        try (PreparedStatement ps = connection.prepareStatement("select sifK from korisnik where korime = ?")){
            ps.setString(1, s);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                return rs.getInt(1);
            }
            return null;
        } catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Integer> getAllUserIds() {
        try (PreparedStatement ps = connection.prepareStatement("select sifk from korisnik")){
            ResultSet rs = ps.executeQuery();
            List<Integer> ids = new ArrayList<>();

            while (rs.next()){
                ids.add(rs.getInt(1));
            }

            return ids;
        } catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Integer> getRecommendedMoviesFromFavoriteGenres(Integer integer) {
        try (PreparedStatement ps = connection.prepareStatement("select F.SifF \n" +
                "from Film F join Ocena O on (F.SifF = O.SifF) join Film_Zanr FZ on (f.SifF = fz.SifF)\n" +
                "where SifZ in (\n" +
                "\tselect SifZ \n" +
                "\tfrom Film_Zanr FZ join Film F on (FZ.SifF = F.SifF) join Ocena O on (O.SifF = F.SifF)\n" +
                "\twhere O.SifK = ?\n" +
                "\tgroup by SifZ\n" +
                "\thaving avg(O.Ocena) >= 8\n" +
                ") and\n" +
                "F.SifF in (\n" +
                "\tselect sifF from Ocena O1\n" +
                "\tgroup by SifF \n" +
                "\thaving (count(*) >= 4 and avg(ocena) >= 7.5) or (count(*) < 4 and avg(ocena) >= 9)\n" +
                ") and\n" +
                "F.SifF not in (\n" +
                "\tselect SifF from Ocena where SifK = ?\n" +
                "\tunion\n" +
                "\tselect SifF from Lista where SifK = ?\n" +
                ")")){

            ps.setInt(1, integer);
            ps.setInt(2, integer);
            ps.setInt(3, integer);
            ResultSet rs = ps.executeQuery();
            List<Integer> ids = new ArrayList<>();
            while (rs.next()){
                ids.add(rs.getInt(1));
            }
            return ids;
        } catch (Exception e){
            e.printStackTrace();
        }


        return new ArrayList<>();
    }

    @Override
    public Integer getRewards(Integer integer) {
        try (PreparedStatement ps = connection.prepareStatement("WITH UserFavoriteGenres AS (\n" +
                "    SELECT FZ.SifZ\n" +
                "    FROM Ocena O\n" +
                "    JOIN Film F ON O.SifF = F.SifF\n" +
                "    JOIN Film_Zanr FZ ON F.SifF = FZ.SifF\n" +
                "    WHERE O.SifK = ?\n" +
                "    GROUP BY FZ.SifZ\n" +
                "    HAVING AVG(O.Ocena) >= 8\n" +
                "),\n" +
                "LowRatedFilms AS (\n" +
                "    SELECT O1.SifF\n" +
                "    FROM Ocena O1\n" +
                "    WHERE O1.SifK <> ?\n" +
                "    GROUP BY O1.SifF\n" +
                "    HAVING AVG(O1.Ocena) < 6\n" +
                ")\n" +
                "SELECT COUNT(*) AS RewardCount\n" +
                "FROM Ocena O\n" +
                "JOIN Film F ON O.SifF = F.SifF\n" +
                "JOIN Film_Zanr FZ ON F.SifF = FZ.SifF\n" +
                "JOIN UserFavoriteGenres UFG ON FZ.SifZ = UFG.SifZ\n" +
                "JOIN LowRatedFilms LRF ON F.SifF = LRF.SifF\n" +
                "WHERE O.SifK = ? AND O.notFirst10 = 1;");
             CallableStatement cs = connection.prepareCall("{ call SP_REWARD_USER (?, ?)}")){


            cs.setInt(1, integer);
            cs.registerOutParameter(2, Types.INTEGER);
            cs.execute();
            return cs.getInt(2);
        } catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<String> getThematicSpecializations(Integer integer) {
        try (PreparedStatement ps = connection.prepareStatement("select OZ.SifT from Ocena O join Oznacen Oz on (O.SifF = Oz.SifF) where O.SifK = ? and O.Ocena >=8 group by SifT having count(*) >= 2")){
            ps.setInt(1, integer);
            ResultSet rs = ps.executeQuery();
            List<String> thematicSpecializations = new ArrayList<>();
            while (rs.next()){
                thematicSpecializations.add(rs.getString(1));
            }
            return  thematicSpecializations;
        } catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public String getUserDescription(Integer integer) {
        try (PreparedStatement ps = connection.prepareStatement("SELECT \n" +
                "    CASE \n" +
                "        WHEN total_ratings < 10 THEN 'nedefinisan'\n" +
                "        WHEN unique_tags < 10 THEN 'fokusiran'\n" +
                "        ELSE 'raznovrsan'\n" +
                "    END AS user_status\n" +
                "FROM (\n" +
                "    SELECT \n" +
                "        COUNT(*) AS total_ratings,\n" +
                "        COUNT(DISTINCT OZ.SifT) AS unique_tags\n" +
                "    FROM Ocena O\n" +
                "    JOIN Oznacen OZ ON O.SifF = OZ.SifF\n" +
                "    WHERE O.SifK = ?\n" +
                ") stats;")){


            ps.setInt(1, integer);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                return rs.getString(1);
            }
        } catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }
}
