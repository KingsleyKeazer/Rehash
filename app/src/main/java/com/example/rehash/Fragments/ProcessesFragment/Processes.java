package com.example.rehash.Fragments.ProcessesFragment;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import androidx.lifecycle.ViewModelProvider;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavDirections;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;

import com.example.rehash.Fragments.ProcessesFragmentsNested.EmptyNested.EmptyProcessesNestedDirections;
import com.example.rehash.MainActivity;
import com.example.rehash.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class Processes extends Fragment {
    private ProcessesViewModel mViewModel;
    ImageButton backButtom;
    NavController navController, mainNavController;
    BottomNavigationView menu;
    NavHostFragment processes_navHostFrag;
    private String response;
    private SharedPreferences preferences;
    public static Processes newInstance() {
        return new Processes();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_processes, container, false);
    }

    public void onViewCreated(@NonNull View view,@Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(ProcessesViewModel.class);
        backButtom = view.findViewById(R.id.processesMainBackButton);
        navController = Navigation.findNavController(getActivity(),R.id.processes_nav_host_fragment);
        mainNavController = Navigation.findNavController(getActivity(),R.id.nav_host_fragment);
        menu = requireActivity().findViewById(R.id.Menu);
        preferences = requireActivity().getSharedPreferences("ProcessesFrag", Context.MODE_PRIVATE);

        backButtom.setOnClickListener(v->{
            Log.d("backButtonOnClick", "Click");
            ReturnBackStack(navController);
        });
        response = ProcessesArgs.fromBundle(getArguments()).getProcessesAction();
        Log.d("worked", response);
        setFragmentViewToFragment(response);
        if (response.equals("None")){
            if (preferences!=null){
                String LastFrag = preferences.getString("LastFragment","none");
                NavDirections action;
                switch (LastFrag){
                    case "encodeImg":
                        action = EmptyProcessesNestedDirections.actionEmptyProcessesNestedToEncodeImgNested();
                        navController.navigate(action);
                        menu.setVisibility(GONE);
                        break;
                    case "encodeTxt":
                        action = EmptyProcessesNestedDirections.actionEmptyProcessesNestedToEncodeTxtNested();
                        navController.navigate(action);
                        menu.setVisibility(GONE);
                        break;
                    case "decode":
                        action= EmptyProcessesNestedDirections.actionEmptyProcessesNestedToDecodeNested();
                        navController.navigate(action);
                        menu.setVisibility(GONE);
                        break;
                    default:

                        break;

                }
            }
        }
    }
    public void setFragmentViewToFragment(String response){
        NavDirections action;
        switch (response){
            case "decode_fragment":
                action= EmptyProcessesNestedDirections.actionEmptyProcessesNestedToDecodeNested();
                navController.navigate(action);
                menu.setVisibility(GONE);
                break;
            case "encode_txt_fragment":
                action = EmptyProcessesNestedDirections.actionEmptyProcessesNestedToEncodeTxtNested();
                navController.navigate(action);
                menu.setVisibility(GONE);
                break;
            case "encode_img_fragment":
                action = EmptyProcessesNestedDirections.actionEmptyProcessesNestedToEncodeImgNested();
                navController.navigate(action);
                menu.setVisibility(GONE);
                break;
            default:
                break;
        }
    }

    public void ReturnBackStack(NavController navController){
        if (!navController.navigateUp()){
            mainNavController.navigateUp();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        menu.setVisibility(VISIBLE);
    }
}