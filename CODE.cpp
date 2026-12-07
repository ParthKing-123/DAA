//WAP IN C++ TO IMPLEMENT UNIPOLAR NRZ , POLAR NRZ L , POLAR NRZI , BIPOLAR ENCODING , MANCHESTER AND DIFFRENTIAL MANCHESTER ENCODING

//UNIPOLAR NRZ 

#include<iostream>

using namespace std;

void uni_polar_nrz(int arr[] , int size)
{
    cout<<"UNI-POLAR NRZ WHERE 0 -> _ AND 1 -> -"<<endl;

    for(int i=0;i<size;i++)
    {
        if(arr[i] == 0)
        {
            cout<<"__";
        }
        if(arr[i] == 1)
        {
            cout << "--";
        }
        if(arr[i] == 0 && arr[i+1] == 1)
        {
            cout<<"|";
        }
        if(arr[i] == 1 && arr[i+1] == 0)
        {
            cout<<"|";
        }
    }
    cout<<endl;
}


void polar_nrz_l(int arr[] , int size)
{
    cout<<"POLAR NRZ-L WHERE 0 -> - AND 1 -> _"<<endl;
    for(int i=0;i<size;i++)
    {
        if(arr[i] == 0)
        {
            cout<<"-";
        }
        if(arr[i] == 1)
        {
            cout << "_";
        }
        if(arr[i] == 0 && arr[i+1] == 1)
        {
            cout<<"|";
        }
        if(arr[i] == 1 && arr[i+1] == 0)
        {
            cout<<"|";
        }
    }

}

int main()
{
    int n;
    cout<<"ENTER THE NUMBER OF ELEMENTS : "<<endl;
    cin >> n;

    int arr[n];

    cout<<"ENTER THE ELEMENTS (ONLY 0 & 1)"<<endl;

    for(int i=0;i<n;i++)
    {
        cin>>arr[i];
    }

    uni_polar_nrz(arr,n);
    polar_nrz_l(arr,n);

    return 0;

}