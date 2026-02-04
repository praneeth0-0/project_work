package org.example.dao;

import org.example.util.DBConnection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeDAOTest {

    @Mock
    private Connection mockConnection;
    @Mock
    private PreparedStatement mockPreparedStatement;
    @Mock
    private ResultSet mockResultSet;

    private EmployeeDAO employeeDAO;

    @BeforeEach
    void setUp() {
        employeeDAO = new EmployeeDAO();
    }

    @Test
    void testGetManagerId_Found() {
        int empId = 101;
        int expectedManagerId = 202;

        try (MockedStatic<DBConnection> mockedDBConnection = Mockito.mockStatic(DBConnection.class)) {
            mockedDBConnection.when(DBConnection::getConnection).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
            when(mockResultSet.next()).thenReturn(true);
            when(mockResultSet.getInt("manager_id")).thenReturn(expectedManagerId);

            Integer actualManagerId = employeeDAO.getManagerId(empId);

            assert actualManagerId != null;
            assert actualManagerId == expectedManagerId;
            verify(mockPreparedStatement).setInt(1, empId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    void testGetManagerId_NotFound() {
        int empId = 999;

        try (MockedStatic<DBConnection> mockedDBConnection = Mockito.mockStatic(DBConnection.class)) {
            mockedDBConnection.when(DBConnection::getConnection).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
            when(mockResultSet.next()).thenReturn(false);

            Integer actualManagerId = employeeDAO.getManagerId(empId);

            assert actualManagerId == null;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
