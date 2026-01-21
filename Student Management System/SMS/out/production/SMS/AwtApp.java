import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class AwtApp {
    public static void main(String[] args) {
        StudentManager manager = new StudentManager();
        manager.loadFromDB();
        new LoginFrame(manager);
    }
}

class LoginFrame extends Frame {
    private final StudentManager manager;
    private final TextField tfUser = new TextField(20);
    private final TextField tfPass = new TextField(20);
    private final Label lblStatus = new Label(" ");

    LoginFrame(StudentManager manager) {
        super("SMS Login");
        this.manager = manager;

        tfPass.setEchoChar('*');

        setLayout(new GridLayout(4, 2, 10, 10));
        add(new Label("Username:"));
        add(tfUser);
        add(new Label("Password:"));
        add(tfPass);

        Button btnLogin = new Button("Login");
        add(btnLogin);
        add(lblStatus);

        btnLogin.addActionListener(e -> doLogin());

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { dispose(); System.exit(0); }
        });

        setSize(350, 180);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void doLogin() {
        String u = tfUser.getText().trim();
        String p = tfPass.getText().trim();

        boolean ok = AuthService.login(u, p);
        if (ok) {
            dispose();
            new MainFrame(manager);
        } else {
            int left = AuthService.getAttemptsLeft();
            lblStatus.setText("Invalid! Attempts left: " + left);
            if (left <= 0) lblStatus.setText("Too many failed attempts.");
        }
    }
}

class MainFrame extends Frame {
    private final StudentManager manager;

    private final CardLayout cards = new CardLayout();
    private final Panel cardPanel = new Panel(cards);

    // Panels
    private final InputPanel inputPanel;
    private final EditUpdatePanel editUpdatePanel;
    private final DeletePanel deletePanel;
    private final ViewPanel viewPanel;

    MainFrame(StudentManager manager) {
        super("Student Management System (AWT)");
        this.manager = manager;

        // Left nav
        Panel nav = new Panel(new GridLayout(7, 1, 8, 8));
        Button btnView = new Button("View All");
        Button btnInput = new Button("Input");
        Button btnEditUpdate = new Button("Edit / Update");
        Button btnDelete = new Button("Delete");
        Button btnReload = new Button("Reload DB");
        Button btnLogout = new Button("Logout");
        Button btnExit = new Button("Exit");

        nav.add(btnView);
        nav.add(btnInput);
        nav.add(btnEditUpdate);
        nav.add(btnDelete);
        nav.add(btnReload);
        nav.add(btnLogout);
        nav.add(btnExit);

        // Create screens
        viewPanel = new ViewPanel(manager);
        inputPanel = new InputPanel(manager, viewPanel);
        editUpdatePanel = new EditUpdatePanel(manager, viewPanel);
        deletePanel = new DeletePanel(manager, viewPanel);

        // Add screens
        cardPanel.add(viewPanel, "VIEW");
        cardPanel.add(inputPanel, "INPUT");
        cardPanel.add(editUpdatePanel, "EDIT");
        cardPanel.add(deletePanel, "DELETE");

        // Button actions
        btnView.addActionListener(e -> {
            viewPanel.refresh();
            cards.show(cardPanel, "VIEW");
        });
        btnInput.addActionListener(e -> cards.show(cardPanel, "INPUT"));
        btnEditUpdate.addActionListener(e -> cards.show(cardPanel, "EDIT"));
        btnDelete.addActionListener(e -> cards.show(cardPanel, "DELETE"));

        btnReload.addActionListener(e -> {
            manager.loadFromDB();
            viewPanel.refresh();
            showMsg("Reloaded from DB.");
        });

        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame(manager);
        });

        btnExit.addActionListener(e -> { dispose(); System.exit(0); });

        setLayout(new BorderLayout(10, 10));
        add(nav, BorderLayout.WEST);
        add(cardPanel, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { dispose(); System.exit(0); }
        });

        setSize(850, 480);
        setLocationRelativeTo(null);
        setVisible(true);

        // Default screen
        cards.show(cardPanel, "VIEW");
    }

    private void showMsg(String msg) {
        Dialog d = new Dialog(this, "Message", true);
        d.setLayout(new BorderLayout());
        d.add(new Label(msg), BorderLayout.CENTER);
        Button ok = new Button("OK");
        ok.addActionListener(e -> d.dispose());
        d.add(ok, BorderLayout.SOUTH);
        d.setSize(300, 120);
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }
}

class InputPanel extends Panel {
    private final StudentManager manager;
    private final ViewPanel viewPanel;

    private final Choice type = new Choice();
    private final TextField tfName = new TextField(20);
    private final TextField tfAge = new TextField(20);
    private final Label lblExtra = new Label("Department:");
    private final TextField tfExtra = new TextField(20);
    private final Label status = new Label(" ");

    InputPanel(StudentManager manager, ViewPanel viewPanel) {
        this.manager = manager;
        this.viewPanel = viewPanel;

        type.add("Student");
        type.add("Teacher");

        setLayout(new GridLayout(6, 2, 10, 10));

        add(new Label("Type:"));
        add(type);
        add(new Label("Name:"));
        add(tfName);
        add(new Label("Age:"));
        add(tfAge);
        add(lblExtra);
        add(tfExtra);

        Button btnSave = new Button("Save");
        add(btnSave);
        add(status);

        type.addItemListener(e -> switchExtraLabel());
        btnSave.addActionListener(e -> save());

        switchExtraLabel();
    }

    private void switchExtraLabel() {
        if ("Student".equals(type.getSelectedItem())) lblExtra.setText("Department:");
        else lblExtra.setText("Subject:");
    }

    private void save() {
        String t = type.getSelectedItem();
        String name = tfName.getText().trim();
        String ageStr = tfAge.getText().trim();
        String extra = tfExtra.getText().trim();

        if (name.isEmpty() || ageStr.isEmpty() || extra.isEmpty()) {
            status.setText("Fill all fields.");
            return;
        }

        int age;
        try { age = Integer.parseInt(ageStr); }
        catch (NumberFormatException ex) { status.setText("Age must be a number."); return; }

        if ("Student".equals(t)) manager.addStudent(name, age, extra);
        else manager.addTeacher(name, age, extra);

        status.setText(t + " saved.");
        tfName.setText("");
        tfAge.setText("");
        tfExtra.setText("");

        viewPanel.refresh();
    }
}

class EditUpdatePanel extends Panel {
    private final StudentManager manager;
    private final ViewPanel viewPanel;

    private final TextField tfId = new TextField(10);
    private final TextField tfName = new TextField(20);
    private final TextField tfAge = new TextField(20);
    private final Label lblExtra = new Label(" ");
    private final TextField tfExtra = new TextField(20);
    private final Label status = new Label(" ");

    private Person loaded = null;

    EditUpdatePanel(StudentManager manager, ViewPanel viewPanel) {
        this.manager = manager;
        this.viewPanel = viewPanel;

        setLayout(new GridLayout(7, 2, 10, 10));

        Button btnLoad = new Button("Load");
        Button btnUpdate = new Button("Update");

        add(new Label("ID:"));
        Panel idRow = new Panel(new FlowLayout(FlowLayout.LEFT));
        idRow.add(tfId);
        idRow.add(btnLoad);
        add(idRow);

        add(new Label("Name:"));
        add(tfName);
        add(new Label("Age:"));
        add(tfAge);
        add(lblExtra);
        add(tfExtra);

        add(btnUpdate);
        add(status);

        btnLoad.addActionListener(e -> load());
        btnUpdate.addActionListener(e -> update());

        setFormEnabled(false);
    }

    private void setFormEnabled(boolean enabled) {
        tfName.setEnabled(enabled);
        tfAge.setEnabled(enabled);
        tfExtra.setEnabled(enabled);
    }

    private void load() {
        loaded = null;
        status.setText(" ");

        int id;
        try { id = Integer.parseInt(tfId.getText().trim()); }
        catch (NumberFormatException ex) { status.setText("ID must be a number."); return; }

        Person p = manager.findById(id);
        if (p == null) {
            status.setText("No person found.");
            setFormEnabled(false);
            return;
        }

        loaded = p;
        tfName.setText(p.name);
        tfAge.setText(String.valueOf(p.age));

        if (p instanceof Student) {
            Student s = (Student) p;
            lblExtra.setText("Department:");
            tfExtra.setText(s.getDept());
        } else if (p instanceof Teacher) {
            Teacher t = (Teacher) p;
            lblExtra.setText("Subject:");
            tfExtra.setText(t.getSubject());
        }

        setFormEnabled(true);
        status.setText("Loaded.");
    }

    private void update() {
        if (loaded == null) { status.setText("Load first."); return; }

        String name = tfName.getText().trim();
        String ageStr = tfAge.getText().trim();
        String extra = tfExtra.getText().trim();

        if (name.isEmpty() || ageStr.isEmpty() || extra.isEmpty()) {
            status.setText("Fill all fields.");
            return;
        }

        int age;
        try { age = Integer.parseInt(ageStr); }
        catch (NumberFormatException ex) { status.setText("Age must be a number."); return; }

        int id = loaded.getId();
        boolean ok;

        if (loaded instanceof Student) ok = manager.updateStudent(id, name, age, extra);
        else ok = manager.updateTeacher(id, name, age, extra);

        status.setText(ok ? "Updated successfully." : "Update failed.");

        if (ok) viewPanel.refresh();
    }
}

class DeletePanel extends Panel {
    private final StudentManager manager;
    private final ViewPanel viewPanel;

    private final TextField tfId = new TextField(15);
    private final Label status = new Label(" ");

    DeletePanel(StudentManager manager, ViewPanel viewPanel) {
        this.manager = manager;
        this.viewPanel = viewPanel;

        setLayout(new GridLayout(4, 2, 10, 10));
        add(new Label("ID to delete:"));
        add(tfId);

        Button btnDelete = new Button("Delete");
        add(btnDelete);
        add(status);

        btnDelete.addActionListener(e -> delete());
    }

    private void delete() {
        int id;
        try { id = Integer.parseInt(tfId.getText().trim()); }
        catch (NumberFormatException ex) { status.setText("ID must be a number."); return; }

        // Find parent Frame safely
        Frame parent = (Frame) Swingish.findParentFrame(this);

        Dialog d = new Dialog(parent, "Confirm", true);
        d.setLayout(new BorderLayout());
        d.add(new Label("Delete ID " + id + " ?"), BorderLayout.CENTER);

        Panel p = new Panel();
        Button yes = new Button("Yes");
        Button no = new Button("No");
        p.add(yes); p.add(no);
        d.add(p, BorderLayout.SOUTH);

        yes.addActionListener(ev -> {
            boolean ok = manager.deleteById(id);
            status.setText(ok ? "Deleted." : "Not found / failed.");
            if (ok) viewPanel.refresh();
            d.dispose();
        });
        no.addActionListener(ev -> d.dispose());

        d.setSize(260, 120);
        d.setLocationRelativeTo(parent);
        d.setVisible(true);
    }
}

class ViewPanel extends Panel {
    private final StudentManager manager;

    private final Choice filter = new Choice();
    private final TextArea area = new TextArea("", 18, 60, TextArea.SCROLLBARS_VERTICAL_ONLY);
    private final Label status = new Label(" ");

    ViewPanel(StudentManager manager) {
        this.manager = manager;

        filter.add("All");
        filter.add("Students");
        filter.add("Teachers");

        Button btnRefresh = new Button("Refresh");

        Panel top = new Panel(new FlowLayout(FlowLayout.LEFT));
        top.add(new Label("Show:"));
        top.add(filter);
        top.add(btnRefresh);

        setLayout(new BorderLayout(10, 10));
        add(top, BorderLayout.NORTH);
        add(area, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> refresh());
        filter.addItemListener(e -> refresh());

        refresh();
    }

    public void refresh() {
        area.setText("");

        List<Person> list = manager.getAllPeople();
        String f = filter.getSelectedItem();

        int count = 0;
        for (Person p : list) {
            if (!matchFilter(p, f)) continue;

            count++;
            area.append(formatPerson(p));
            area.append("\n-------------------------\n");
        }

        if (count == 0) area.setText("No data to show.");
        status.setText("Showing: " + count);
    }

    private boolean matchFilter(Person p, String f) {
        if ("All".equals(f)) return true;
        if ("Students".equals(f)) return (p instanceof Student);
        if ("Teachers".equals(f)) return (p instanceof Teacher);
        return true;
    }

    private String formatPerson(Person p) {
        StringBuilder sb = new StringBuilder();

        if (p instanceof Student) {
            Student s = (Student) p;
            sb.append("Type: Student\n");
            sb.append("ID: ").append(p.getId()).append("\n");
            sb.append("Name: ").append(p.name).append("\n");
            sb.append("Age: ").append(p.age).append("\n");
            sb.append("Department: ").append(s.getDept()).append("\n");
        } else if (p instanceof Teacher) {
            Teacher t = (Teacher) p;
            sb.append("Type: Teacher\n");
            sb.append("ID: ").append(p.getId()).append("\n");
            sb.append("Name: ").append(p.name).append("\n");
            sb.append("Age: ").append(p.age).append("\n");
            sb.append("Subject: ").append(t.getSubject()).append("\n");
        } else {
            sb.append("Type: Unknown\n");
            sb.append("ID: ").append(p.getId()).append("\n");
            sb.append("Name: ").append(p.name).append("\n");
            sb.append("Age: ").append(p.age).append("\n");
        }

        return sb.toString();
    }
}

/**
 * AWT helper to locate parent Frame without hardcoding getParent().getParent()...
 */
class Swingish {
    static Component findParentFrame(Component c) {
        Component cur = c;
        while (cur != null && !(cur instanceof Frame)) {
            cur = cur.getParent();
        }
        return (cur != null) ? cur : new Frame();
    }
}
