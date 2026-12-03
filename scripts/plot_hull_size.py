from plot import *
import math

def plot_number():
    fig = plt.figure(figsize=(12, 7))
    for i,cls in enumerate(["A","B","C","D"],start=1):
        ax = plt.subplot(2,2,i)
        ax.set_title(f"Dataset {cls}")
        plot(ax,"hull_size_"+cls+".txt","")
        ax.set_xlabel("Size of the dataset")
        ax.set_ylabel("Size of the convex hull")
        
        
    
    fig.tight_layout()
    plt.show()

plot_number()