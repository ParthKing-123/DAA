#include <iostream>
#include <string>

using namespace std;


void printBitHeader(const string& input) 
{
    cout << "\nBit Index: |";
    for (size_t i = 0; i < input.length(); i++) {
        cout << "  B" << i << "  |";
    }
    cout << "\nData Bits: |";
    for (char b : input) {
        cout << "  " << b << "   |";
    }
    cout << "\n-----------+";
    for (size_t i = 0; i < input.length(); i++) {
        cout << "-------+";
    }
    cout << "\n";
}


void unipolarNRZ(string input) 
{
    cout << "\n=== Unipolar NRZ Waveform ===";
    printBitHeader(input);

    string topRow = " +1V       |";
    string botRow = "  0V       |";

    for (char bit : input) {
        if (bit == '1') {
            topRow += " ----- |";
            botRow += "       |";
        } else {
            topRow += "       |";
            botRow += " _____ |";
        }
    }
    cout << topRow << "\n" << botRow << "\n\n";
}

 
void polarNRZL(string input) 
{
    cout << "\n=== Polar NRZ-L Waveform ===";
    printBitHeader(input);

    string topRow = " +1V       |";
    string botRow = " -1V       |";

    for (char bit : input) {
        if (bit == '0') {          
            topRow += " ----- |";
            botRow += "       |";
        } else {                   
            topRow += "       |";
            botRow += " _____ |";
        }
    }
    cout << topRow << "\n" << botRow << "\n\n";
}


void bipolarAMI(string input) 
{
    cout << "\n=== Bipolar AMI Waveform ===";
    printBitHeader(input);

    string topRow = " +1V       |";
    string midRow = "  0V       |";
    string botRow = " -1V       |";

    int last = -1;
    for (char bit : input) {
        if (bit == '0') {
            topRow += "       |";
            midRow += " ----- |";
            botRow += "       |";
        } else {
            last *= -1;
            if (last == 1) {
                topRow += " ----- |";
                midRow += "       |";
                botRow += "       |";
            } else {
                topRow += "       |";
                midRow += "       |";
                botRow += " _____ |";
            }
        }
    }
    cout << topRow << "\n" << midRow << "\n" << botRow << "\n\n";
}


void manchesterencoding(string input)
 {
    cout << "\n=== Manchester Encoding Waveform ===";
    printBitHeader(input);

    string topRow = " High      |";
    string botRow = " Low       |";

    for (char bit : input) {
        if (bit == '1') { 
            topRow += "   +-- |";
            botRow += " --+   |";
        } else {        
            topRow += " --+   |";
            botRow += "   +-- |";
        }
    }
    cout << topRow << "\n" << botRow << "\n\n";
}


void diffmanchesterencoding(string input) 
{
    cout << "\n=== Differential Manchester Encoding Waveform ===";
    printBitHeader(input);

    string topRow = " High      |";
    string botRow = " Low       |";

    bool currentLevel = true; 

    for (char bit : input) {
        if (bit == '0') {
            currentLevel = !currentLevel; 
        }

        if (currentLevel) { 
            topRow += " --+   |";
            botRow += "   +-- |";
        } else {           
            topRow += "   +-- |";
            botRow += " --+   |";
        }

        currentLevel = !currentLevel; 
    }
    cout << topRow << "\n" << botRow << "\n\n";
}


void displayAllWaveforms(string input) {
    cout << "\n=========================================";
    cout << "\n    DISPLAYING ALL ENCODING SCHEMES     ";
    cout << "\n=========================================\n";
    unipolarNRZ(input);
    polarNRZL(input);
    bipolarAMI(input);
    manchesterencoding(input);
    diffmanchesterencoding(input);
}


int main() 
{
    int choice;
    string data;

    do {
        cout << "===========================\n";
        cout << " Choose Encoding Scheme:\n";
        cout << "===========================\n";
        cout << "1. Unipolar NRZ\n";
        cout << "2. Polar NRZ-L\n";
        cout << "3. Bipolar AMI\n";
        cout << "4. Manchester Encoding\n";
        cout << "5. Differential Manchester Encoding\n";
        cout << "6. Display ALL Waveforms\n";
        cout << "7. Exit\n";
        cout << "Enter your choice (1-7): ";
        cin >> choice;

        if (choice >= 1 && choice <= 6) {
            cout << "Enter Binary Data: ";
            cin >> data;
        }

        switch (choice) {
            case 1:
                unipolarNRZ(data);
                break;
            case 2:
                polarNRZL(data);
                break;
            case 3:
                bipolarAMI(data);
                break;
            case 4:
                manchesterencoding(data);
                break;
            case 5:
                diffmanchesterencoding(data);
                break;
            case 6:
                displayAllWaveforms(data);
                break;
            case 7:
                cout << "\nProgram Terminated.\n";
                break;
            default:
                cout << "\nInvalid Choice!\n";
        }

    } while (choice != 7);

    return 0;
}