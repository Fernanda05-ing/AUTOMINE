# Referencia de la API de AUTOMINE

Todas las rutas empiezan por **`/AutomineApi`** (por ejemplo `https://automine-ten.vercel.app/AutomineApi/Health`).
Salvo `Login`, `LoginGoogle`, `ForgotPassword`, `ResetPassword`, `PublicConfig`, `Health` y la validación pública de certificados,
todas exigen el encabezado `Authorization: Bearer <token>` y el rol adecuado (ver [README](../README.md#roles)).

La documentación interactiva, con los cuerpos de cada petición y respuesta, está en Swagger:
`/AutomineApi/swagger-ui.html` (local: http://localhost:8081/AutomineApi/swagger-ui.html).

Esta lista se generó a partir del código fuente.

## Seguridad, usuarios y parámetros

| Método | Ruta |
|---|---|
| GET | `/AccessLog` |
| GET | `/Audit` |
| POST | `/ChangePassword` |
| POST | `/CreateUser` |
| PUT | `/EditUser` |
| POST | `/ForgotPassword` |
| GET | `/Health` |
| POST | `/Login` |
| POST | `/LoginGoogle` |
| POST | `/Logout` |
| GET | `/Profile` |
| GET | `/Profile/{id}` |
| GET | `/PublicConfig` |
| POST | `/ResetPassword` |
| GET | `/Roles` |
| GET | `/Settings` |
| PUT | `/Settings/{clave}` |
| GET | `/Users` |
| PUT | `/Users/{id}/Status` |

## Empleados

| Método | Ruta |
|---|---|
| POST | `/Employee` |
| GET | `/Employee/{id}` |
| PUT | `/Employee/{id}` |
| GET | `/Employee/{id}/Contracts` |
| POST | `/Employee/{id}/Contracts` |
| PUT | `/Employee/{id}/Deactivate` |
| GET | `/Employee/{id}/Documents` |
| POST | `/Employee/{id}/Documents` |
| DELETE | `/Employee/{id}/Documents/{documentoId}` |
| GET | `/Employee/{id}/Documents/{documentoId}` |
| GET | `/Employee/{id}/History` |
| POST | `/Employee/{id}/History` |
| PUT | `/Employee/{id}/Reactivate` |
| GET | `/Employees` |
| GET | `/Employees/Options` |
| GET | `/Employees/Summary` |

## Nómina

| Método | Ruta |
|---|---|
| POST | `/Payroll` |
| DELETE | `/Payroll/Detail/{id}` |
| GET | `/Payroll/Detail/{id}` |
| PUT | `/Payroll/Detail/{id}` |
| GET | `/Payroll/Detail/{id}/Payslip` |
| POST | `/Payroll/Generate` |
| GET | `/Payroll/Period/{id}` |
| PUT | `/Payroll/Period/{id}/Approve` |
| GET | `/Payroll/Period/{id}/Detail` |
| GET | `/Payroll/Periods` |
| GET | `/Payroll/{idEmpleado}` |

## Nómina electrónica (formato DIAN)

| Método | Ruta |
|---|---|
| GET | `/Payroll/Detail/{id}/Dian` |
| GET | `/Payroll/Period/{id}/Dian` |

## Consignaciones

| Método | Ruta |
|---|---|
| POST | `/Transfer` |
| POST | `/Transfer/Batch/{periodoId}` |
| GET | `/Transfer/{id}` |
| PUT | `/Transfer/{id}/Approve` |
| GET | `/Transfer/{id}/Receipt` |
| POST | `/Transfer/{id}/Receipt` |
| PUT | `/Transfer/{id}/Void` |
| GET | `/Transfers` |
| GET | `/Transfers/{idEmpleado}` |

## Certificados laborales

| Método | Ruta |
|---|---|
| POST | `/Certificate` |
| GET | `/Certificate/Detail/{id}/Pdf` |
| GET | `/Certificate/Validate/{codigo}` |
| GET | `/Certificate/{idEmpleado}` |
| PUT | `/Certificate/{id}/Void` |
| GET | `/Certificates` |

## Incapacidades

| Método | Ruta |
|---|---|
| GET | `/Disabilities` |
| GET | `/Disabilities/Summary` |
| POST | `/Disability` |
| GET | `/Disability/{id}` |
| PUT | `/Disability/{id}/Cancel` |
| PUT | `/Disability/{id}/Review` |
| GET | `/Disability/{id}/Support` |
| PUT | `/Disability/{id}/Support` |

## Vacaciones, prestaciones y liquidación de retiro

| Método | Ruta |
|---|---|
| GET | `/Benefits` |
| GET | `/Benefits/Employee/{empleadoId}` |
| POST | `/Benefits/Settle` |
| POST | `/Employee/{id}/Settlement` |
| POST | `/Employee/{id}/Settlement/Preview` |
| GET | `/Settlement/{id}/Pdf` |
| GET | `/Settlements` |
| POST | `/Vacation` |
| PUT | `/Vacation/{id}/Cancel` |
| PUT | `/Vacation/{id}/Review` |
| GET | `/Vacations` |
| GET | `/Vacations/Balance/{empleadoId}` |
| GET | `/Vacations/Simulate` |
| GET | `/Vacations/Summary` |

## Asistencia con reconocimiento facial

| Método | Ruta |
|---|---|
| GET | `/Attendance` |
| POST | `/Attendance/ApplyToPayroll` |
| POST | `/Attendance/Mark` |
| GET | `/Attendance/Summary` |
| PUT | `/Attendance/{id}/Cancel` |
| GET | `/Attendance/{id}/Photo` |
| DELETE | `/Employee/{id}/Face` |
| POST | `/Employee/{id}/Face` |
| GET | `/Employee/{id}/Face/Photo` |
| GET | `/Faces` |
| GET | `/Faces/Consent` |
| GET | `/Faces/Status` |

## Inventario y maquinaria

| Método | Ruta |
|---|---|
| GET | `/Inventory` |
| POST | `/Inventory` |
| GET | `/Inventory/Alerts` |
| GET | `/Inventory/Movements` |
| POST | `/Inventory/Movements` |
| GET | `/Inventory/{id}` |
| PUT | `/Inventory/{id}` |
| PUT | `/Inventory/{id}/Active/{activo}` |
| GET | `/Inventory/{id}/Kardex` |
| GET | `/Machinery` |
| POST | `/Machinery` |
| GET | `/Machinery/Alerts` |
| GET | `/Machinery/{id}` |
| PUT | `/Machinery/{id}` |
| POST | `/Machinery/{id}/Maintenance` |

## Producción

| Método | Ruta |
|---|---|
| GET | `/Fronts` |
| POST | `/Fronts` |
| PUT | `/Fronts/{id}` |
| GET | `/Production` |
| POST | `/Production` |
| GET | `/Production/DailyReport` |
| GET | `/Production/Indicators` |
| DELETE | `/Production/{id}` |
| GET | `/Production/{id}` |
| PUT | `/Production/{id}` |
| PUT | `/Production/{id}/Assignments` |
| GET | `/Shifts/{idEmpleado}` |

## SG-SST (accidentes, EPP, capacitaciones, riesgos)

| Método | Ruta |
|---|---|
| POST | `/Accident` |
| GET | `/Accident/{id}` |
| PUT | `/Accident/{id}` |
| GET | `/Accidents` |
| GET | `/Accidents/Employee/{idEmpleado}` |
| GET | `/Epp` |
| POST | `/Epp` |
| GET | `/Epp/Employee/{idEmpleado}` |
| GET | `/Risks` |
| POST | `/Risks` |
| DELETE | `/Risks/{id}` |
| PUT | `/Risks/{id}` |
| GET | `/Sst/Summary` |
| GET | `/Training` |
| POST | `/Training` |
| GET | `/Training/Employee/{idEmpleado}` |
| GET | `/Training/{id}` |
| PUT | `/Training/{id}` |
| PUT | `/Training/{id}/Attendance` |
| PUT | `/Training/{id}/Status` |

## Salud ocupacional e indicadores

| Método | Ruta |
|---|---|
| POST | `/MedicalExam` |
| GET | `/MedicalExam/{id}/Support` |
| GET | `/MedicalExams` |
| GET | `/MedicalExams/Status` |
| GET | `/Sst/Indicators` |

## Inspecciones preoperacionales

| Método | Ruta |
|---|---|
| POST | `/Inspection` |
| GET | `/Inspection/{id}` |
| GET | `/Inspection/{id}/Photo/{fotoId}` |
| GET | `/Inspections` |
| GET | `/Inspections/Checklists` |

## Contabilidad

| Método | Ruta |
|---|---|
| GET | `/Accounting/Balance` |
| DELETE | `/Accounting/Entry/{id}` |
| GET | `/Accounting/IncomeStatement` |
| GET | `/Accounting/Trend` |
| GET | `/Expense` |
| POST | `/Expense` |
| GET | `/Income` |
| POST | `/Income` |
| GET | `/PettyCash` |
| POST | `/PettyCash` |

## Reportes y tablero

| Método | Ruta |
|---|---|
| GET | `/Dashboard` |
| GET | `/Kpis` |
| GET | `/Reports/{tipo}/{formato}` |

## Mensajes (chat interno)

| Método | Ruta |
|---|---|
| GET | `/Contacts` |
| GET | `/Conversations` |
| POST | `/Messages` |
| GET | `/Messages/{usuarioId}` |
| GET | `/Unread` |

## Correo

| Método | Ruta |
|---|---|
| GET | `/Status` |
| POST | `/Test` |

## Notificaciones push

| Método | Ruta |
|---|---|
| POST | `/Devices` |
| POST | `/Devices/Remove` |
| GET | `/Push/Status` |

## Parámetros con vigencia

| Método | Ruta |
|---|---|
| GET | `/Settings/Validity` |
| POST | `/Settings/Validity` |
| DELETE | `/Settings/Validity/{id}` |

_Total: 180 rutas._
