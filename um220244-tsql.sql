SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
create proc [dbo].[SP_REWARD_USER]
	@SifK int,
    @count int output
as
begin

    WITH UserFavoriteGenres AS (
        SELECT FZ.SifZ
        FROM Ocena O
        JOIN Film F ON O.SifF = F.SifF
        JOIN Film_Zanr FZ ON F.SifF = FZ.SifF
        WHERE O.SifK = @SifK
        GROUP BY FZ.SifZ
        HAVING AVG(O.Ocena) >= 8
    ),
    LowRatedFilms AS (
        SELECT O1.SifF
        FROM Ocena O1
        WHERE O1.SifK <> @SifK
        GROUP BY O1.SifF
        HAVING AVG(O1.Ocena) < 6
    )

    SELECT @count = COUNT(*)
    FROM Ocena O
    JOIN Film F ON O.SifF = F.SifF
    JOIN Film_Zanr FZ ON F.SifF = FZ.SifF
    JOIN UserFavoriteGenres UFG ON FZ.SifZ = UFG.SifZ
    JOIN LowRatedFilms LRF ON F.SifF = LRF.SifF
    WHERE O.SifK = @SifK AND O.notFirst10 = 1

end
GO
/****** Object:  StoredProcedure [dbo].[SP_REWARD_USER_]    Script Date: 21/09/2025 20:24:26 ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE proc [dbo].[SP_REWARD_USER_]
as
begin

declare @CursorK cursor
declare @SifK int, @SifF int, @SifZ int
declare @Grade decimal(10,3)
declare @GradeZ decimal(10,3)
declare @Reward bit

--Reset rewards for recalculation
update korisnik set BrNagrada = 0 where 1=1

-- Get all users who have 10 or more reviews
set @CursorK = cursor for
select SifK, SifF from Ocena where Ocena.notFirst10 = 1
open @CursorK
fetch next from @CursorK into @SifK, @SifF

while @@FETCH_STATUS=0
begin



	--Set the bit that the user will NOT be rewarder
	--Check at the end of while to see if he should be rewarded
	set @Reward = 0

	--Check if film is low graded without the grade of the current user and skip if it isn't
	set @Grade = (select avg(Ocena) from Ocena where SifK <> @SifK and SifF = @SifF)
	if @Grade >= 6 continue

	
	declare @CursorZ cursor

	--Get all the genres for the film which is low graded
	set @CursorZ = cursor for
	select SifZ from Film_Zanr where SifF = @SifF

	open @CursorZ
	fetch next from @CursorZ into @SifZ

	--Check if any genre is this users favourite
	while @@FETCH_STATUS=0
	begin
		
		--Get the average grade for a genre from the users reviews and check if it is a favourite
		set @GradeZ = (Select avg(Ocena) from Ocena O join Film F on (O.SifF = F.SifF) join Film_Zanr FZ on (F.SifF = FZ.SifF) where O.SifK = @SifK and FZ.SifZ = @SifZ)

		if @GradeZ >= 8 
		begin
			set @Reward = 1
			break				--He should be rewarded and stop looking
		end

		fetch next from @CursorZ into @SifZ
	end

	close @CursorZ
	deallocate @CursorZ

	if @Reward = 1		--User should be rewarder call update
	begin
		update Korisnik set BrNagrada = BrNagrada+1 where SifK = @SifK
	end


	fetch next from @CursorK into @SifK, @SifF
end


close @CursorK
deallocate @CursorK
end
GO
/****** Object:  StoredProcedure [dbo].[spReset]    Script Date: 21/09/2025 20:24:26 ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE proc [dbo].[spReset]
as
begin


	EXEC sp_MSForEachTable 'DISABLE TRIGGER ALL ON ?'

	EXEC sp_MSForEachTable 'ALTER TABLE ? NOCHECK CONSTRAINT ALL'

	EXEC sp_MSForEachTable 'DELETE FROM ?'
	exec sp_MSForEachTable 'DBCC CHECKIDENT(''?'', RESEED, 0)'


	EXEC sp_MSForEachTable 'ALTER TABLE ? CHECK CONSTRAINT ALL'

	EXEC sp_MSForEachTable 'ENABLE TRIGGER ALL ON ?'

end
GO


create trigger TR_BLOCK_EXTREME_
on Ocena
instead of insert
as
begin
	declare @Cursor cursor
	declare @SifK int, @SifF int, @SifZ int, @Ocena int, @CntE int, @CntN int
	declare @Insert bit
	declare @notFirst10 bit


	--Get the inserted grades in order to check them
	set @Cursor = cursor for
	select SifK, SifF, Ocena, notFirst10 from inserted
	open @Cursor

	--Iterating through the grades
	fetch next from @Cursor into @SifK, @SifF, @Ocena, @notFirst10
	while @@FETCH_STATUS=0
	begin

		--Set the bit that the grade WILL be inserted
		--Check at the end of while loop to see if it is inserted
		set @Insert = 1
		
		--If the grade is extreme perform the check, otherwise it is inserted no matter what
		if @Ocena in (1, 10) begin
			declare @CursorZ cursor

			--Iterate through the genres of the film and check if the user violated the extreme grading rule
			set @CursorZ = cursor for
			select SifZ from Film_Zanr where SifF=@SifF
			open @CursorZ

			fetch next from @CursorZ into @SifZ
			while @@FETCH_STATUS=0
			begin

				--Get the count of extreme grades for this genre and user
				set @CntE = (select count(Ocena) from Ocena O join Film F on (O.SifF = F.SifF) join Film_Zanr FZ on (F.SifF = FZ.SifF) where O.SifK = @SifK and FZ.SifZ = @SifZ and O.Ocena in (1,10))

				--Get the count of neutral grades for this genre and user
				set @CntN = (select count(Ocena) from Ocena O join Film F on (O.SifF = F.SifF) join Film_Zanr FZ on (F.SifF = FZ.SifF) where O.SifK = @SifK and FZ.SifZ = @SifZ and O.Ocena in (6, 7, 8))

				--Check the extreme grades constraint if true mark to not be inserted and return
				if @CntN < 3 and @CntE > 3
				begin
					set @Insert = 0
					break
				end
				fetch next from @CursorZ into @SifZ
			end
			close @CursorZ
			deallocate @CursorZ
		end

		if @Insert = 1			--If the grade passed insert it into the table
		begin
			

			insert into Ocena values (@SifK, @SifF, @Ocena, @notFirst10)
		end

		fetch next from @Cursor into @SifK, @SifF, @Ocena, @notFirst10
	end
	close @Cursor
	deallocate @Cursor
end
Go