package coffeeshop.view;

import coffeeshop.domain.Role;
import javafx.scene.control.ToggleButton;

final class RoleToggles {

    private RoleToggles() {
    }

    static Role selected(ToggleButton admin, ToggleButton employee) {
        if (admin.isSelected()) {
            return Role.ADMIN;
        }
        if (employee.isSelected()) {
            return Role.EMPLOYEE;
        }
        return null;
    }
}