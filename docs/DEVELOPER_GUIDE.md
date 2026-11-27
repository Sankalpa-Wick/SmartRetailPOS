# Developer Guide
Architecture: Swing UI → services → DAO/JDBC → MySQL. Sales and purchases use transactions; checkout locks product rows, validates stock, inserts the sale/items, updates stock, then commits or rolls back.

JasperReports is included. Add JRXML templates under `src/main/resources/reports`, compile them, and supply a JDBC connection and parameters. Before deployment, use a least-privilege DB account, protect `db.properties`, rotate demo passwords, schedule backups, and add audit logging.
