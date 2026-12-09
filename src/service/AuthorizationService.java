package service;

import model.*;

public class AuthorizationService {

    public boolean isAdmin(User user) {
        return user != null && "Admin".equals(user.getRole());

    }

    public boolean isEmployee(User user) {
        return user != null && "Employee".equals(user.getRole());

    }

    public boolean isCustomer(User user) {

        return user != null && "Customer".equals(user.getRole());
    }

    public boolean canUpdateProfile(User user) {
        return isAdmin(user) || isCustomer(user) || isEmployee(user);
    }

    public boolean canManageVehicles(User user) {

        return isAdmin(user);

    }

    public boolean canManageVehicleTypes(User user) {

        return isAdmin(user);

    }

    public boolean canViewReports(User user) {

        return isAdmin(user);

    }

    public boolean canManageUsers(User user) {
        return isAdmin(user);

    }

    public boolean canCreateRental(User user) {

        return isEmployee(user);
    }

    public boolean canModifyOrCancelRental(User user) {
        return isEmployee(user);
    }

    public boolean canReturnVehicle(User user) {
        return isEmployee(user);
    }

    public boolean canUpdateVehicleStatus(User user) {
        return isEmployee(user);
    }

    public boolean canSearchVehicles(User user) {
        return isCustomer(user) || isEmployee(user) || isAdmin(user);
    }

    public boolean canViewVehicleAvailability(User user) {
        return isCustomer(user) || isEmployee(user) || isAdmin(user);
    }

}
