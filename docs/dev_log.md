# Dev Log
01/08/2026 – Planning and Project Setup

Today I planned the overall direction of the project based on SDG 1 – No Poverty. After considering several ideas, I decided to build a Microfinance Loan Tracker because it demonstrates how technology can help NGOs and community lenders manage loans for low-income borrowers.

I sketched the UML class diagram and identified the major components that the application would require. I also organised the project structure in IntelliJ using the recommended ScalaFX project layout.

The initial work completed today included:
• Created the ScalaFX project structure.
• Set up the main application window.
• Planned the four core system features.
• Designed the domain model for borrowers and loans.
• Created the initial model classes and helper objects.
• Confirmed that the project compiled successfully before continuing development.

The focus today was establishing a solid foundation before implementing the application features.

02/08/2026 – Core Business Logic Development

Today's focus was implementing the application's backend logic.

I developed the loan management model by creating different loan types that inherit from a common base class. This helped satisfy the object-oriented programming requirements while keeping the code reusable.

Work completed:
• Implemented the loan hierarchy (Micro Loan, Emergency Loan and Group Loan).
• Developed LoanService to manage loan-related operations.
• Implemented borrower management logic.
• Added validation to prevent invalid loan information from being entered.
• Created CSV persistence so borrower and loan data can be saved and loaded.
• Performed initial testing to verify that data could be stored correctly.

During development I made several adjustments to improve the overall class design and reduce duplicated code.

03/08/2026 – ScalaFX User Interface Development

Today I concentrated on building the graphical user interface.

After the backend logic was functioning, I connected the service layer with multiple ScalaFX screens so users could interact with the application through a clean interface.

Features completed today included:
• Developed the Borrowers screen.
• Developed the Loans screen.
• Connected UI components to LoanService.
• Added input validation with user-friendly error messages.
• Improved screen navigation between different pages.
• Tested adding and editing borrower information through the interface.

Several layout adjustments were made to improve readability and create a more consistent user experience.

04/08/2026 – Feature Integration and Dashboard

Today's objective was completing the remaining application features.

I implemented the repayment management functionality and connected it with the existing loan records. After this, I created the dashboard to provide users with an overview of loan information.

Tasks completed:
• Implemented the Repayments screen.
• Added repayment recording functionality.
• Developed the Dashboard screen.
• Integrated RiskCalculator to estimate loan risk.
• Connected all application screens together.
• Fixed several bugs related to data updates and screen refreshes.
• Performed integration testing across all major features.

By the end of today, all required project features were functioning together correctly.

05/08/2026 – Testing, Documentation and Finalisation

The final day focused on improving code quality and preparing the project for submission.

I reviewed the entire project to ensure all major requirements in the assignment brief were satisfied. I tested each feature multiple times to ensure data persistence worked correctly after restarting the application.

Final tasks completed included:
• Fixed minor bugs discovered during testing.
• Improved code readability through refactoring.
• Updated project documentation.
• Completed the UML diagram.
• Completed the README and project reflection.
• Completed the AI interaction log and AI reflection.
• Reviewed the project in preparation for the viva presentation.
• Performed final testing of all four application features.

The application was successfully completed and prepared for submission.

My honest weakness answer for viva Phase 3 (S5-4 / S5-5) 

Found by actually testing the app: LoanService.recordRepayment accepts ANY positive amount, even more than the loan's remaining balance. Pay RM110 on a RM108 debt and the extra RM2 is silently recorded with no error and no credit — it just disappears from the borrower's perspective. 

Weakness (specific, not generic): recordRepayment validates that the amount is a positive number, but never checks it against loan.totalRepayableRM - paidSoFar. The Either-based validation chain in that method has a gap. 

Concrete fix: add one more guard clause to the existing for-comprehension in recordRepayment — _ <- Either.cond(amount <= remainingBalance, (), "Amount exceeds remaining balance.") — computed the same way LoanService already sums repayments.all for the PaidOff check. Same pattern already used three times in that method, just one more line. Given another week I'd also add an overpaidRM field so any accidental excess becomes credit toward the borrower's next loan instead of just being rejected outright. 