package student;

import rs.ac.bg.etf.sab.operations.GeneralOperations;

import java.sql.CallableStatement;
import java.sql.Connection;

public class um220244_GeneralOperations implements GeneralOperations {

    Connection connection;

    public um220244_GeneralOperations(){
        connection = DB.getInstance().getConnection();
    }

    @Override
    public void eraseAll() {
        try (CallableStatement cs = connection.prepareCall("execute spReset")){
            cs.execute();
        } catch (Exception e){

        }
    }
}
