from plot import *
import math

def plot_number():
    fig = plt.figure()
    for i,cls in enumerate(["A","B","C","D"],start=1):
        ax = plt.subplot(2,2,i)
        ax.set_title(f"Dataset {cls}")
        plot(ax,"hull_size_"+cls+".txt","")
        ax.set_xlabel("Size of the dataset")
        ax.set_ylabel("Size of the convex hull")
        
        
    
    plt.show()

plot_number()