CREATE PROCEDURE contract_analyzer.sp_expire_contracts
    AS
BEGIN

    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    DECLARE @processed_contracts INT = 0;
    DECLARE @current_timestamp DATETIME2(3) = SYSUTCDATETIME();
    DECLARE @current_date DATE = CAST(@current_timestamp AS DATE);

BEGIN TRY

BEGIN TRANSACTION;

UPDATE contract_analyzer.contracts
SET
    status = 'EXPIRED',
    updated_at = @current_timestamp
WHERE status = 'ACTIVE'
  AND end_date < @current_date;

SET @processed_contracts = @@ROWCOUNT;

COMMIT TRANSACTION;

SELECT
    @processed_contracts AS processed_contracts,
    @current_timestamp AS processed_at;

END TRY
BEGIN CATCH

IF XACT_STATE() <> 0
            ROLLBACK TRANSACTION;

        THROW;

END CATCH;

END;
GO